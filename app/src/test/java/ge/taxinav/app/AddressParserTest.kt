package ge.taxinav.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Invented wordings. Replace with real captured Bolt notifications when available. */
class AddressParserTest {
    private fun parse(vararg s: String) = AddressParser.parse(s.toList())

    @Test fun labelled() = assertEquals(
        Ride("Rustaveli Avenue 8, Tbilisi", "Chavchavadze Avenue 37"),
        parse("New ride", "Pickup: Rustaveli Avenue 8, Tbilisi\nDrop-off: Chavchavadze Avenue 37"))

    @Test fun georgian() = assertEquals(
        Ride("რუსთაველის გამზირი 8", "ჭავჭავაძის გამზირი 37"),
        parse("რუსთაველის გამზირი 8 → ჭავჭავაძის გამზირი 37"))

    @Test fun georgianUnlabelled() = assertEquals(
        Ride("აღმაშენებლის ქ. 12", null), parse("ახალი შეკვეთა", "აღმაშენებლის ქ. 12"))

    @Test fun russian() = assertEquals(
        Ride("ул. Пушкина 5", null), parse("Новый заказ", "ул. Пушкина 5"))

    @Test fun repeatedFieldsAreNotTwoAddresses() = assertEquals(
        Ride("Kostava Street 14", null), parse("Kostava Street 14", "Kostava Street 14"))

    @Test fun ordinaryMessagesIgnored() {
        assertNull(parse("You're online", "Waiting for orders"))
        assertNull(parse("New ride request", "4 min away, 12.50 GEL"))
        assertNull(parse("Earn 20 GEL more this weekend"))
    }
}
