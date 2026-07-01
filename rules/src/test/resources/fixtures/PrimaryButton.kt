package fixtures

/*
 * Clean fixture for ComposeA11yLint — NO rule should fire on this file.
 * Demonstrates the correct accessible patterns. Lives under test/resources (not compiled).
 */

import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

@Composable
fun PrimaryButton(onClick: () -> Unit) {
    // Material Button already carries Role.Button and a 48dp+ touch target.
    Button(onClick = onClick) {
        // Decorative icon paired with visible text → contentDescription = null is correct.
        Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null)
        Text(text = stringResource(R.string.submit))
    }
}
