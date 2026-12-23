# The host and patcher refer to these methods by descriptor, not Java call sites.
# R8 also creates synthetic listeners after applying keep rules. Short names
# such as La; collide with the host (and across independently compiled MPEs).
-dontobfuscate
-dontoptimize
# Keep the direct package (including nested adapters) but not AGP's generated
# resource classes in the module-specific namespaces below it.
-keep class org.local.x2.* { *; }
-keep interface org.local.x2.* { *; }
