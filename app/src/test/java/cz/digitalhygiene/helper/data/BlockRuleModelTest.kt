package cz.digitalhygiene.helper.data

import cz.digitalhygiene.helper.data.model.BlockRule
import org.junit.Assert.assertEquals
import org.junit.Test

class BlockRuleModelTest {

    @Test
    fun testBlockRuleCreationAndDefaults() {
        val rule = BlockRule(
            id = 1,
            packageName = "com.facebook.katana,com.instagram.android",
            appLabel = "Social Media Group",
            ruleType = "limit",
            limitMinutes = 30,
            lockMechanism = "pin",
            pinCode = "1234"
        )

        assertEquals(1, rule.id)
        assertEquals("com.facebook.katana,com.instagram.android", rule.packageName)
        assertEquals("Social Media Group", rule.appLabel)
        assertEquals("limit", rule.ruleType)
        assertEquals(true, rule.isEnabled)
        assertEquals(30, rule.limitMinutes)
        assertEquals("pin", rule.lockMechanism)
        assertEquals("1234", rule.pinCode)
    }
}
