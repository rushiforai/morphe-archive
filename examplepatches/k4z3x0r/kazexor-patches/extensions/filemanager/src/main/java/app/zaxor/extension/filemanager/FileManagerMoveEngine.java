/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerMoveEngine.java

package app.zaxor.extension.filemanager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Clean-room local Move Engine (Move, never Copy) with silent conflict auto-rename
 * ({@code photo (1).jpg}) and permanent batch-atomic Undo/Redo stacks.
 */
public final class FileManagerMoveEngine {

    public static final class MoveRecord {
        public final String sourcePath;
        public final String destPath;

        public MoveRecord(String sourcePath, String destPath) {
            this.sourcePath = sourcePath;
            this.destPath = destPath;
        }
    }

    public static final class MoveBatch {
        public final List<MoveRecord> records;
        public final String destFolderName;

        public MoveBatch(List<MoveRecord> records, String destFolderName) {
            this.records = Collections.unmodifiableList(new ArrayList<>(records));
            this.destFolderName = destFolderName != null ? destFolderName : "";
        }
    }

    private FileManagerMoveEngine() {}

    public static File resolveConflictFreeDestination(File destDir, String originalName) {
        File candidate = new File(destDir, originalName);
        if (!candidate.exists()) return candidate;
        int dot = originalName.lastIndexOf('.');
        boolean hasExt = dot > 0 && dot < originalName.length() - 1;
        String stem = hasExt ? originalName.substring(0, dot) : originalName;
        String ext = hasExt ? originalName.substring(dot) : "";
        int counter = 1;
        while (true) {
            File next = new File(destDir, stem + " (" + counter + ")" + ext);
            if (!next.exists()) return next;
            counter++;
        }
    }

    public static MoveRecord moveSingle(File source, File destDir, boolean silentAutoRename) {
        if (source == null || destDir == null || !source.exists()) return null;
        if (!destDir.exists() && !destDir.mkdirs()) return null;
        if (!destDir.isDirectory()) return null;

        try {
            File srcCanon = source.getCanonicalFile();
            File dstCanon = destDir.getCanonicalFile();
            File parentCanon = source.getParentFile() != null ? source.getParentFile().getCanonicalFile() : null;
            if (dstCanon.equals(parentCanon) || dstCanon.equals(srcCanon)) return null;
            if (source.isDirectory() && dstCanon.getPath().startsWith(srcCanon.getPath() + File.separator)) {
                return null;
            }
        } catch (Throwable ignored) {}

        File target = silentAutoRename
                ? resolveConflictFreeDestination(destDir, source.getName())
                : new File(destDir, source.getName());
        if (!silentAutoRename && target.exists()) return null;

        if (moveAtomicOrCopy(source, target)) {
            return new MoveRecord(source.getAbsolutePath(), target.getAbsolutePath());
        }
        return null;
    }

    public static MoveBatch moveBatch(List<File> sources, File destDir, boolean silentAutoRename) {
        List<MoveRecord> moved = new ArrayList<>();
        if (sources != null) {
            for (File src : sources) {
                MoveRecord rec = moveSingle(src, destDir, silentAutoRename);
                if (rec != null) moved.add(rec);
            }
        }
        return new MoveBatch(moved, destDir != null ? destDir.getName() : "");
    }

    private static boolean moveAtomicOrCopy(File src, File dst) {
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (src.renameTo(dst)) return true;
        if (src.isDirectory()) {
            return copyDirectoryAndDelete(src, dst);
        }
        try {
            long expected = src.length();
            try (FileInputStream in = new FileInputStream(src);
                 FileOutputStream out = new FileOutputStream(dst)) {
                byte[] buf = new byte[64 * 1024];
                int r;
                while ((r = in.read(buf)) > 0) {
                    out.write(buf, 0, r);
                }
                out.flush();
            }
            if (dst.exists() && dst.length() == expected) {
                return src.delete();
            }
            dst.delete();
            return false;
        } catch (Throwable t) {
            dst.delete();
            return false;
        }
    }

    private static boolean copyDirectoryAndDelete(File srcDir, File dstDir) {
        if (!dstDir.exists() && !dstDir.mkdirs()) return false;
        File[] children = srcDir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (!moveAtomicOrCopy(child, new File(dstDir, child.getName()))) return false;
            }
        }
        return srcDir.delete();
    }

    public static final class UndoRedoManager {
        private final Deque<MoveBatch> undoStack = new ArrayDeque<>();
        private final Deque<MoveBatch> redoStack = new ArrayDeque<>();
        private final int maxHistory;

        public UndoRedoManager() {
            this(100);
        }

        public UndoRedoManager(int maxHistory) {
            this.maxHistory = Math.max(1, maxHistory);
        }

        public synchronized boolean canUndo() {
            return !undoStack.isEmpty();
        }

        public synchronized boolean canRedo() {
            return !redoStack.isEmpty();
        }

        public synchronized int undoCount() {
            return undoStack.size();
        }

        public synchronized int redoCount() {
            return redoStack.size();
        }

        public synchronized void record(MoveBatch batch) {
            if (batch == null || batch.records.isEmpty()) return;
            undoStack.addLast(batch);
            while (undoStack.size() > maxHistory) {
                undoStack.removeFirst();
            }
            redoStack.clear();
        }

        public synchronized MoveBatch undo() {
            MoveBatch batch = undoStack.pollLast();
            if (batch == null) return null;
            List<MoveRecord> restored = new ArrayList<>();
            for (int i = batch.records.size() - 1; i >= 0; i--) {
                MoveRecord rec = batch.records.get(i);
                File cur = new File(rec.destPath);
                File orig = new File(rec.sourcePath);
                if (!cur.exists()) continue;
                File origParent = orig.getParentFile();
                if (origParent == null) continue;
                if (!origParent.exists()) origParent.mkdirs();
                File target = orig.exists()
                        ? resolveConflictFreeDestination(origParent, orig.getName())
                        : orig;
                if (moveAtomicOrCopy(cur, target)) {
                    restored.add(new MoveRecord(target.getAbsolutePath(), rec.destPath));
                }
            }
            if (!restored.isEmpty()) {
                List<MoveRecord> forward = new ArrayList<>(restored);
                Collections.reverse(forward);
                redoStack.addLast(new MoveBatch(forward, batch.destFolderName));
                return new MoveBatch(restored, batch.destFolderName);
            }
            return null;
        }

        public synchronized MoveBatch redo() {
            MoveBatch batch = redoStack.pollLast();
            if (batch == null) return null;
            List<MoveRecord> reapplied = new ArrayList<>();
            for (MoveRecord rec : batch.records) {
                File src = new File(rec.sourcePath);
                File dst = new File(rec.destPath);
                if (!src.exists()) continue;
                File dstParent = dst.getParentFile();
                if (dstParent == null) continue;
                if (!dstParent.exists()) dstParent.mkdirs();
                File target = dst.exists()
                        ? resolveConflictFreeDestination(dstParent, dst.getName())
                        : dst;
                if (moveAtomicOrCopy(src, target)) {
                    reapplied.add(new MoveRecord(rec.sourcePath, target.getAbsolutePath()));
                }
            }
            if (!reapplied.isEmpty()) {
                undoStack.addLast(new MoveBatch(reapplied, batch.destFolderName));
                return new MoveBatch(reapplied, batch.destFolderName);
            }
            return null;
        }
    }
}
