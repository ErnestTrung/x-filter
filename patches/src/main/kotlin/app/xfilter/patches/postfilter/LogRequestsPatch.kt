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

/**
 * Apollo's variables-to-JSON function (com.apollographql.apollo.api.i0.b in 12.19.1), static, with
 * the GraphQL operation as p0. Every GraphQL request builder calls it for queries such as
 * HomeTimeline, whether the variables go into the URL or a POST body.
 */
internal object VariablesJsonFingerprint : Fingerprint(
    definingClass = "Lcom/apollographql/apollo/api/",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lcom/apollographql/apollo/api/", "Lcom/apollographql/apollo/api/"),
    filters = listOf(string("customScalarAdapters")),
)

// Temporary: for finding request-side topic parameters. Delete with RequestLog.java once done.
@Suppress("unused")
val logRequestsPatch = patch(
    name = "Log requests",
    description = "Debug: logs every API request URL and GraphQL query variables to logcat (tag XFilter).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(postFilterPatch)

    execute {
        ClientHeaderBuilderFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, Lapp/xfilter/extension/RequestLog;->log(Ljava/net/URI;)V",
        )
        VariablesJsonFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, Lapp/xfilter/extension/RequestLog;->operation(Ljava/lang/Object;)V",
        )
    }
}
