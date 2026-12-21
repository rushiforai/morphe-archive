import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.HevalRegistryCodec

/**
 * The registry string the Patch settings patch writes for [features]: each feature filed under its home group
 * ([HevalGroup.filed]) and then encoded. Smoke tests compare `Registry.encoded()` with this.
 */
fun encodeRegistry(features: List<HevalFeature>): String = HevalRegistryCodec.encode(HevalGroup.filed(features))
