// StarRating composable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun StarRating(
    rating: Double,
    starsLabel: String,
    modifier: Modifier = Modifier,
    maxRating: Int = 5
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val fullStars = rating.toInt()
            val halfStar = rating - fullStars >= 0.5

            for (i in 1..fullStars) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Star",
                    tint = MaterialTheme.colors.background
                )
            }

            if (halfStar) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Half Star",
                    tint = MaterialTheme.colors.background
                )
            }

            for (i in (fullStars + if (halfStar) 1 else 0) until maxRating) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Empty Star",
                    tint = Color.Gray
                )
            }
        }
        Spacer(modifier = Modifier.size(4.dp))
        Text(text = starsLabel, color = MaterialTheme.colors.background)
    }

}