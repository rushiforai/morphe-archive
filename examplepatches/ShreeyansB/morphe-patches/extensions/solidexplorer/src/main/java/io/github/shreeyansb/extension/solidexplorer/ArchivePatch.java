package io.github.shreeyansb.extension.solidexplorer;

import android.content.Intent;
import android.util.Log;

import androidx.work.Data;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import kotlin.jvm.JvmClassMappingKt;
import kotlin.reflect.KClass;
import pl.solidexplorer.SEApp;
import pl.solidexplorer.common.plugin.Identifier;
import pl.solidexplorer.files.TempManager;
import pl.solidexplorer.filesystem.FileSystem;
import pl.solidexplorer.filesystem.FileSystemDescriptor;
import pl.solidexplorer.filesystem.SEFile;
import pl.solidexplorer.filesystem.archive.ArchiveFileMap;
import pl.solidexplorer.filesystem.archive.ArchiveFileSystem;
import pl.solidexplorer.filesystem.local.LocalFileSystem;
import pl.solidexplorer.operations.OperationJob;
import pl.solidexplorer.operations.SOSManager;
import pl.solidexplorer.operations.impl.CopySosOperation;
import pl.solidexplorer.plugins.archiver.ExtractSosOperation;

/**
 * Archive extraction fixes for Solid Explorer.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class ArchivePatch {
    private static final String TAG = "MorpheSolidExplorer";

    /**
     * Preference key of the fast archive copy setting.
     */
    public static final String PREF_FAST_ARCHIVE_COPY = "morphe_fast_archive_copy";

    /**
     * Input data key of an extract job, with the path of a file listing the archive entries
     * to extract. Without it, the job extracts the whole archive, as the app does.
     */
    private static final String KEY_SELECTION_FILE = "morphe_selection_file";

    private static final String SELECTION_DIRECTORY = "morphe_archive_selection";

    /**
     * Separates the entry paths in a selection file. Paths can not contain it.
     */
    private static final char SELECTION_SEPARATOR = '\0';

    private static final long SELECTION_FILE_MAX_AGE_MILLIS = 7L * 24 * 60 * 60 * 1000;

    // region Fix extract button.

    /**
     * Injection point, replacing the call that enqueues the extract job of the extract button
     * shown inside an opened archive.
     * <p>
     * The app passes the file system of the opened archive as the target file system, so the job
     * tries to write the extracted files into the read only archive and fails.
     * The folder picker of the button only shows local folders, so they are written with
     * the local file system instead.
     */
    public static OperationJob enqueueExtractJob(Class type, Collection sourceFiles, FileSystem sourceFileSystem,
                                                 SEFile targetFile, FileSystem targetFileSystem, Intent intent, Data data) {
        FileSystem fixedTargetFileSystem = targetFileSystem;
        if (targetFileSystem == null || targetFileSystem instanceof ArchiveFileSystem) {
            try {
                fixedTargetFileSystem = LocalFileSystem.publicInstance();
            } catch (Throwable ex) {
                Log.e(TAG, "Could not get the local file system", ex);
            }
        }

        return SOSManager.enqueueJob(type, sourceFiles, sourceFileSystem, targetFile, fixedTargetFileSystem, intent, data);
    }

    // endregion

    // region Fast archive copy.

    /**
     * Injection point, at the start of the method that enqueues every file operation job.
     * <p>
     * Copying files out of an archive reads each file with a separate extraction. For solid
     * archives, such as most 7z and RAR files, each extraction decompresses the archive
     * from the start, so copying many files can take hours. The copy is replaced with an extract job
     * of the selected entries, which extracts all of them in a single pass.
     *
     * @return The extract job, or null to enqueue the original job.
     */
    public static OperationJob redirectArchiveCopy(KClass type, Collection sourceFiles, FileSystem sourceFileSystem,
                                                   SEFile targetDirectory, FileSystem targetFileSystem) {
        try {
            if (!(sourceFileSystem instanceof ArchiveFileSystem)) {
                return null;
            }
            if (type == null || JvmClassMappingKt.getJavaClass(type) != CopySosOperation.class) {
                return null;
            }
            if (!Settings.getBoolean(PREF_FAST_ARCHIVE_COPY, true)) {
                return null;
            }
            if (targetDirectory == null || targetFileSystem == null
                    || targetFileSystem instanceof ArchiveFileSystem
                    || sourceFiles == null || sourceFiles.isEmpty()) {
                return null;
            }

            ArchiveFileSystem archiveFileSystem = (ArchiveFileSystem) sourceFileSystem;
            SEFile archiveFile = archiveFileSystem.getArchiveFile();
            FileSystem container = archiveFileSystem.getContainer();
            if (archiveFile == null || container == null) {
                return null;
            }
            // Archives of network locations are browsed from a temporary copy, which an extract job
            // deletes when it finishes. Use the original copy for these, so the open archive keeps working.
            if (TempManager.getInstance().isTempFile(archiveFile)) {
                return null;
            }

            FileSystemDescriptor descriptor = archiveFileSystem.getDescriptor();
            Identifier identifier = descriptor == null ? null : descriptor.getPluginIdentifier();
            if (identifier == null) {
                return null;
            }

            List<String> paths = new ArrayList<>(sourceFiles.size());
            for (Object item : sourceFiles) {
                if (!(item instanceof SEFile)) {
                    return null;
                }
                String path = ((SEFile) item).getPath();
                if (path == null || path.isEmpty() || "/".equals(path)
                        || path.indexOf(SELECTION_SEPARATOR) >= 0) {
                    return null;
                }
                paths.add(path);
            }

            File selectionFile = writeSelection(paths);

            Data appInputData = ExtractSosOperation.buildInputData(
                    descriptor.getPassword(),
                    archiveFileSystem.getEncoding(),
                    identifier
            );
            Data inputData = new Data.Builder()
                    .putAll(appInputData)
                    .putString(KEY_SELECTION_FILE, selectionFile.getAbsolutePath())
                    .build();

            Log.d(TAG, "Copying " + paths.size() + " archive entries with a single extraction");

            return SOSManager.enqueueJob(
                    ExtractSosOperation.class,
                    Collections.singletonList(archiveFile),
                    container,
                    targetDirectory,
                    targetFileSystem,
                    null,
                    inputData
            );
        } catch (Throwable ex) {
            Log.e(TAG, "Could not copy with a single extraction, using the default copy", ex);
            return null;
        }
    }

    /**
     * Injection point, at the start of the constructor of the state of an extract job,
     * which holds the entries of the archive to extract.
     *
     * @param operation The extract job.
     * @param fileMap   All entries of the archive.
     * @return The entries to extract. For a copy, the selected entries moved to the root,
     * so they are extracted directly into the target folder.
     */
    public static ArchiveFileMap filterFileMap(Object operation, ArchiveFileMap fileMap) {
        if (!(operation instanceof ExtractSosOperation) || fileMap == null) {
            return fileMap;
        }

        Data inputData = ((ExtractSosOperation) operation).getInputData();
        String selectionPath = inputData == null ? null : inputData.getString(KEY_SELECTION_FILE);
        if (selectionPath == null) {
            return fileMap;
        }

        List<String> paths;
        try {
            paths = readSelection(new File(selectionPath));
        } catch (IOException ex) {
            // Never extract the whole archive in place of the selected files.
            throw new IllegalStateException("The list of archive entries to copy is missing", ex);
        }

        ArchiveFileMap selection = new ArchiveFileMap();
        try {
            for (String path : paths) {
                SEFile entry = fileMap.find(path);
                if (entry == null) {
                    Log.w(TAG, "Archive entry not found: " + path);
                    continue;
                }
                addRebased(fileMap, selection, entry, path, getParentPath(path));
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Could not prepare the archive entries to copy", ex);
        }

        return selection;
    }

    /**
     * Adds an entry, and all entries in it if it is a directory, with the paths relative to a directory.
     */
    private static void addRebased(ArchiveFileMap source, ArchiveFileMap target, SEFile entry,
                                   String originalPath, String baseDirectory) throws Exception {
        String relativePath = originalPath.substring(baseDirectory.length());
        if (!relativePath.startsWith("/")) {
            relativePath = "/" + relativePath;
        }

        // The entries belong to the file map of this job only, so they can be changed.
        entry.setPathAndName(relativePath);
        entry.setParentId(getParentPath(relativePath));
        target.add(entry);

        if (entry.isDirectory()) {
            for (SEFile child : source.get(originalPath)) {
                String childPath = child.getPath();
                if (childPath != null) {
                    addRebased(source, target, child, childPath, baseDirectory);
                }
            }
        }
    }

    private static String getParentPath(String path) {
        int index = path.lastIndexOf('/');
        return index <= 0 ? "/" : path.substring(0, index);
    }

    private static File getSelectionDirectory() {
        File directory = new File(SEApp.get().getCacheDir(), SELECTION_DIRECTORY);
        //noinspection ResultOfMethodCallIgnored
        directory.mkdirs();
        return directory;
    }

    /**
     * Writes the paths of the entries to copy to a file. The input data of a job
     * is limited in size, and the app has no string array support.
     */
    private static File writeSelection(List<String> paths) throws IOException {
        File directory = getSelectionDirectory();
        deleteOldSelections(directory);

        StringBuilder builder = new StringBuilder();
        for (String path : paths) {
            builder.append(path).append(SELECTION_SEPARATOR);
        }

        File file = new File(directory, UUID.randomUUID() + ".txt");
        try (OutputStream stream = new FileOutputStream(file)) {
            stream.write(builder.toString().getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    private static List<String> readSelection(File file) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream stream = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = stream.read(buffer)) > 0) {
                bytes.write(buffer, 0, read);
            }
        }

        String content = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        List<String> paths = new ArrayList<>();
        int start = 0;
        int end;
        while ((end = content.indexOf(SELECTION_SEPARATOR, start)) >= 0) {
            if (end > start) {
                paths.add(content.substring(start, end));
            }
            start = end + 1;
        }
        return paths;
    }

    /**
     * Selection files are kept while their job can still be resumed, and deleted when they are old.
     */
    private static void deleteOldSelections(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        long oldest = System.currentTimeMillis() - SELECTION_FILE_MAX_AGE_MILLIS;
        for (File file : files) {
            if (file.lastModified() < oldest) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }

    // endregion
}
