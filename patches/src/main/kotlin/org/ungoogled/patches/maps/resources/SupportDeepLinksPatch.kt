package org.ungoogled.patches.maps.resources

import app.morphe.patcher.patch.resourcePatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

@Suppress("unused")
val supportDeepLinksPatch = resourcePatch(
    name = "Support deep links",
    description = "Removes autoVerify from web intent filters to allow opening map links " +
        "(maps.google.com, goo.gl) by default, and adds comgooglemaps scheme support.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val filters = manifest.getElementsByTagName("intent-filter")
            var unverified = 0

            for (i in 0 until filters.length) {
                val filter = filters.item(i) as Element

                // Remove android:autoVerify="true" so Android doesn't block unverified domains
                if (filter.hasAttribute("android:autoVerify")) {
                    filter.removeAttribute("android:autoVerify")
                    unverified++
                }

                // Check if this filter has scheme="geo"
                val dataElements = filter.getElementsByTagName("data")
                var hasGeo = false
                for (j in 0 until dataElements.length) {
                    val data = dataElements.item(j) as Element
                    if (data.getAttribute("android:scheme") == "geo") {
                        hasGeo = true
                        break
                    }
                }

                if (hasGeo) {
                    // Add comgooglemaps and comgooglemaps-x-callback schemes
                    val doc = filter.ownerDocument
                    val scheme1 = doc.createElement("data")
                    scheme1.setAttribute("android:scheme", "comgooglemaps")
                    filter.appendChild(scheme1)

                    val scheme2 = doc.createElement("data")
                    scheme2.setAttribute("android:scheme", "comgooglemaps-x-callback")
                    filter.appendChild(scheme2)
                }
            }
        }
    }
}
