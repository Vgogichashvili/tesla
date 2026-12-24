package ge.taxinav.app

import org.junit.Assert.assertEquals
import org.junit.Test

class NavLinkTest {
    private fun check(expected: String?, link: String) = assertEquals(link, expected, NavLink.destination(link))

    @Test fun googleNavigation() {
        check("41.6971,44.7990", "google.navigation:q=41.6971,44.7990&mode=d")
        check("41.6971,44.7990", "google.navigation:q=41.6971%2C44.7990")
        check("Rustaveli Ave 8, Tbilisi", "google.navigation:q=Rustaveli+Ave+8,+Tbilisi")
    }

    @Test fun geo() {
        check("41.6971,44.7990", "geo:41.6971,44.7990")
        check("41.6971,44.7990", "geo:41.6971,44.7990;u=35?z=17")
        check("41.7,44.8", "geo:0,0?q=41.7,44.8(Pickup)")
        check("რუსთაველის 8", "geo:0,0?q=%E1%83%A0%E1%83%A3%E1%83%A1%E1%83%97%E1%83%90%E1%83%95%E1%83%94%E1%83%9A%E1%83%98%E1%83%A1%208")
    }

    @Test fun waze() {
        check("41.7,44.8", "waze://?ll=41.7,44.8&navigate=yes")
        check("41.7,44.8", "https://waze.com/ul?ll=41.7%2C44.8&navigate=yes")
    }

    @Test fun googleMapsWebUsesDestinationNotOrigin() {
        check("41.7,44.8", "https://www.google.com/maps/dir/?api=1&origin=41.1,44.1&destination=41.7,44.8")
        check("41.7,44.8", "http://maps.google.com/maps?saddr=41.1,44.1&daddr=41.7,44.8")
    }

    @Test fun nothingUsable() {
        check(null, "geo:0,0")
        check(null, "waze://")
        check(null, "geo:0,0?q=")
        check(null, "https://www.google.com/maps")
    }
}
