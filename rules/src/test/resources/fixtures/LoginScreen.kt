package fixtures

/*
 * Planted-issue fixture for ComposeA11yLint.
 * Every rule (1–5) should fire somewhere in this file once implemented.
 * This file lives under test/resources and is NOT compiled — it is fed to rules as text.
 */

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen() {
    // Rule 1 — junk resource-id contentDescription (should FIRE)
    Image(
        painter = painterResource(R.drawable.logo),
        contentDescription = "ic_logo",
    )

    // Rule 1 — empty contentDescription on a meaningful icon (should FIRE)
    Icon(
        painter = painterResource(R.drawable.avatar),
        contentDescription = "",
    )

    // Rule 1 — PASS: real label via stringResource (should NOT fire)
    Image(
        painter = painterResource(R.drawable.banner),
        contentDescription = stringResource(R.string.promo_banner),
    )

    // Rule 5 — heading-styled Text without heading() semantics (should FIRE once Rule 5 lands)
    Text(text = "Sign in", style = MaterialTheme.typography.headlineSmall)

    // Rule 2 — 24dp clickable, below the 48dp target (should FIRE once Rule 2 lands)
    Box(modifier = Modifier.size(24.dp).clickable { onForgotPassword() })

    // Rule 3 — opaque clickable, no role/label (should FIRE once Rule 3 lands)
    Card(modifier = Modifier.clickable { onSelectAccount() }) {
        Icon(painter = painterResource(R.drawable.check), contentDescription = null)
    }
}

// Rule 4 — custom interactive composable, no semantics/role (should FIRE once Rule 4 lands)
@Composable
fun PowerToggle(isOn: Boolean, onToggle: () -> Unit) {
    Box(modifier = Modifier.clickable { onToggle() }) {
        // draws a custom switch, exposes no role or state
    }
}
