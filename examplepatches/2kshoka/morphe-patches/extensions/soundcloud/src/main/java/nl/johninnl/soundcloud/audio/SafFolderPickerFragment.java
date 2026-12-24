package nl.johninnl.soundcloud.audio;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;

/**
 * Headless platform Fragment for Android Storage Access Framework folder picking (ACTION_OPEN_DOCUMENT_TREE)
 * without requiring any bytecode patch on SoundCloud's Activity.onActivityResult().
 */
@SuppressWarnings("deprecation")
public final class SafFolderPickerFragment extends Fragment {

    public interface Callback {
        void onFolderPicked(Uri treeUri);
        void onCancelled();
    }

    private static final String FRAG_TAG = "morphe_saf_folder_picker";
    private static final int REQ_CODE = 0x4D41;

    private Callback callback;
    private boolean launched;

    public static void pickFolder(Activity activity, Callback callback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (callback != null) callback.onCancelled();
            return;
        }
        FragmentManager fm = activity.getFragmentManager();
        Fragment old = fm.findFragmentByTag(FRAG_TAG);
        if (old != null) {
            try {
                fm.beginTransaction().remove(old).commitAllowingStateLoss();
            } catch (Throwable ignored) {
            }
        }
        SafFolderPickerFragment frag = new SafFolderPickerFragment();
        frag.callback = callback;
        try {
            fm.beginTransaction().add(frag, FRAG_TAG).commitAllowingStateLoss();
            fm.executePendingTransactions();
        } catch (Throwable t) {
            if (callback != null) callback.onCancelled();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(false);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        launchPickerIfNeeded();
    }

    @Override
    public void onResume() {
        super.onResume();
        launchPickerIfNeeded();
    }

    private void launchPickerIfNeeded() {
        if (launched || !isAdded()) return;
        launched = true;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQ_CODE);
        } catch (Throwable t) {
            finish(null);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_CODE) return;
        Uri treeUri = (resultCode == Activity.RESULT_OK && data != null) ? data.getData() : null;
        if (treeUri != null) {
            try {
                int takeFlags = data.getFlags()
                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                if (takeFlags != 0 && getActivity() != null) {
                    getActivity().getContentResolver().takePersistableUriPermission(treeUri, takeFlags);
                }
            } catch (Throwable ignored) {
            }
        }
        finish(treeUri);
    }

    private void finish(Uri treeUri) {
        Callback cb = this.callback;
        this.callback = null;
        try {
            if (isAdded() && getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (Throwable ignored) {
        }
        if (cb != null) {
            if (treeUri != null) cb.onFolderPicked(treeUri);
            else cb.onCancelled();
        }
    }

    public static Uri createDocumentInTree(Context ctx, Uri treeUri, String mimeType, String displayName) {
        if (ctx == null || treeUri == null || displayName == null) return null;
        try {
            ContentResolver resolver = ctx.getContentResolver();
            String docId = DocumentsContract.getTreeDocumentId(treeUri);
            Uri parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId);
            return DocumentsContract.createDocument(resolver, parentDocUri, mimeType, displayName);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
