extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
}

// Runtime styling uses Android framework ViewGroup APIs only.
// Do not add a compileOnly RecyclerView dependency: Samsung Music may not
// package unused RecyclerView nested types such as RecyclerView.ItemDecoration.
