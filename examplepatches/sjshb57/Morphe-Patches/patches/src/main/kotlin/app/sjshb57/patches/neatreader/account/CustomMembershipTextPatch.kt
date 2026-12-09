package app.sjshb57.patches.neatreader.account

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val DEFAULT_TEXT = "若非群玉山头见，会向瑶台月下逢"

@Suppress("unused")
val customMembershipTextPatch = patch(
    name = "Custom Membership Text",
    description = "Changes the Simplified Chinese membership label to the text specified in patch options.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Account")

    val memberText = stringOption(
        key = "memberText",
        default = DEFAULT_TEXT,
        title = "Membership text",
        description = "The text shown in place of the membership label.",
        required = true
    )

    execute {
        resourceXml("res/values-zh-rCN/strings.xml").use { strings ->
            listOf("member", "no_member").forEach { name ->
                val member = strings.resource(name)
                check(member.tag == "string")
                member.text = memberText.value!!
            }
        }
    }
}
