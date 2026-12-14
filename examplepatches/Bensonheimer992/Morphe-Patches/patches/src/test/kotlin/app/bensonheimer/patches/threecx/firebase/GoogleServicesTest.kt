package app.bensonheimer.patches.threecx.firebase

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val PACKAGE = "com.tcx.sipphone14"

// Shaped like a file from the Firebase console, with a client of another app before the one of 3CX.
private fun file(
    projectInfo: String = """"project_number": "123456789012", "project_id": "dummy-test",
        "storage_bucket": "dummy-test.appspot.com", "firebase_url": "https://dummy-test.firebaseio.com"""",
    appId: String = "1:123456789012:android:fedcba9876543210",
    packageName: String = PACKAGE,
    apiKey: String = """{ "current_key": "AIzaDummyKey-1" }""",
) = """
    {
      "project_info": { $projectInfo },
      "client": [
        {
          "client_info": {
            "mobilesdk_app_id": "1:123456789012:android:0123456789abcdef",
            "android_client_info": { "package_name": "com.example.other" }
          },
          "api_key": [ { "current_key": "AIzaOtherKey" } ]
        },
        {
          "client_info": {
            "mobilesdk_app_id": "$appId",
            "android_client_info": { "package_name": "$packageName" }
          },
          "oauth_client": [
            { "client_id": "123456789012-android.apps.googleusercontent.com", "client_type": 1 },
            { "client_id": "123456789012-web.apps.googleusercontent.com", "client_type": 3 }
          ],
          "api_key": [ $apiKey ],
          "services": { "appinvite_service": { "other_platform_oauth_client": [] } }
        }
      ],
      "configuration_version": "1"
    }
"""

private fun assertFails(message: String, json: String) =
    assertContains(assertFailsWith<PatchException> { googleServicesResources(json, PACKAGE) }.message!!, message)

class GoogleServicesTest {
    @Test
    fun mapsTheClientOfThePackage() {
        assertEquals(
            mapOf(
                "google_app_id" to "1:123456789012:android:fedcba9876543210",
                "gcm_defaultSenderId" to "123456789012",
                "google_api_key" to "AIzaDummyKey-1",
                "google_crash_reporting_api_key" to "AIzaDummyKey-1",
                "project_id" to "dummy-test",
                "google_storage_bucket" to "dummy-test.appspot.com",
                "firebase_database_url" to "https://dummy-test.firebaseio.com",
                "default_web_client_id" to "123456789012-web.apps.googleusercontent.com",
            ),
            googleServicesResources(file(), PACKAGE),
        )
    }

    @Test
    fun emptiesWhatTheFileDoesNotHave() {
        val resources = googleServicesResources(
            file(projectInfo = """"project_number": 123456789012, "project_id": "dummy-test"""")
                .replace(""", "client_type": 3""", """, "client_type": 2"""),
            PACKAGE,
        )
        assertEquals("123456789012", resources["gcm_defaultSenderId"])
        assertEquals("", resources["google_storage_bucket"])
        assertEquals("", resources["firebase_database_url"])
        assertEquals("", resources["default_web_client_id"])
    }

    @Test
    fun failsForAnotherPackage() =
        assertFails(
            "has no client for the package $PACKAGE, only for [com.example.other, com.tcx.sipphone]",
            file(packageName = "com.tcx.sipphone"),
        )

    @Test
    fun failsForMissingValues() {
        assertFails("has no project_info", """{ "client": [] }""")
        assertFails("has no project_info/project_number", file(projectInfo = """"project_id": "dummy-test""""))
        assertFails("has no project_info/project_id", file(projectInfo = """"project_number": "123456789012""""))
        assertFails("has no mobilesdk_app_id for $PACKAGE", file(appId = ""))
        assertFails("has no api_key/current_key for $PACKAGE", file(apiKey = """{ "current_key": "" }"""))
        assertFails("has no client for the package $PACKAGE, only for [none]", """{ "project_info": {
            "project_number": "1", "project_id": "x" } }""")
    }

    @Test
    fun failsForAnAppIdOfAnotherProject() =
        assertFails(
            "has the app ID 1:999:android:fedcba9876543210, which does not belong to the project number 123456789012",
            file(appId = "1:999:android:fedcba9876543210"),
        )

    @Test
    fun failsForBrokenJson() {
        assertFails("is not valid JSON: Unexpected end at character 13", """{ "client": """)
        assertFails("is not valid JSON: Expected ',' or '}'", file().trim().dropLast(1))
        assertFails("is not valid JSON: Expected a name", file().replace(""""configuration_version": "1"""", ""))
        assertFails("is not valid JSON: Unexpected 'dummy-test'", file().replace("\"dummy-test\"", "dummy-test"))
        assertFails("is not valid JSON: Bad \\u escape", file(appId = "\\u12"))
        assertFails("is not valid JSON: Unexpected 'x'", file() + "x")
        assertFails("is not a JSON object", "[]")
        assertFails("is not valid JSON: Unexpected end at character 1", "")
    }
}
