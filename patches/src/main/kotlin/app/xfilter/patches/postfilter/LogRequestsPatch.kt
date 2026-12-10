package app.xfilter.patches.postfilter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.xfilter.patches.shared.Constants.COMPATIBILITY_X

/**
 * X's client header builder (com.twitter.network.h1 in 12.19.1), called for each API request
 * with the request URI as p1. Same method Piko's "Spoof client version" patch hooks.
 */
internal object ClientHeaderBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/twitter/network/",
    returnType = "V",
    parameters = listOf("Ljava/net/URI;", "Lcom/twitter/util/user/UserIdentifier;", "Lcom/twitter/network/"),
    filters = listOf(string("User-Agent"), string("X-Twitter-Client-Version")),
)

// Temporary: for finding request-side topic parameters. Delete with RequestLog.java once done.
@Suppress("unused")
val logRequestsPatch = patch(
    name = "Log requests",
    description = "Debug: logs every API request URL to logcat (tag XFilter).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(postFilterPatch)

    execute {
        ClientHeaderBuilderFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, Lapp/xfilter/extension/RequestLog;->log(Ljava/net/URI;)V",
        )
    }
}
