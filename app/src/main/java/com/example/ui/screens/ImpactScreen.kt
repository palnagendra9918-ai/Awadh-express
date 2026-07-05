package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

@Composable
fun ImpactScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    // Interactive Calculator state
    var deliveriesPerDay by remember { mutableStateOf(10f) }
    var averageFare by remember { mutableStateOf(150f) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Impact Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF388E3C), Color(0xFF81C784))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "The Awadh Express Economy Model 🇮🇳",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Lucknow's Direct-to-Rider Open Logistics Network. Why are we cheaper yet pay more?",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // How It Works Explanation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kyun Awadh Express Sasta Or Behtar Hai?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Other apps (Porter, Swiggy, Zomato, Dunzo) charge massive corporate commissions (25% to 30%) from delivery riders and inflate the bill for customers using 'handling fees' and 'peak surges'.\n\n" +
                                "Awadh Express operates on a flat 5% platform fee to maintain servers. 95% of your fare goes directly into the rider's pocket, and there are NO hidden fees for customers. This passes all benefits to the local Lucknow community!",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Interactive Earning Calculator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rider Monthly Kamaai Calculator (कमाई कैलकुलेटर)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Deliveries per day slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Deliveries / Day (रोजाना बुकिंग):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${deliveriesPerDay.toInt()} Jobs", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = deliveriesPerDay,
                        onValueChange = { deliveriesPerDay = it },
                        valueRange = 1f..30f,
                        steps = 29
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Average fare slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Average Ride Fare (औसत किराया):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("₹${averageFare.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = averageFare,
                        onValueChange = { averageFare = it },
                        valueRange = 40f..500f,
                        steps = 46
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // Calculation Results
                    val dailyGross = deliveriesPerDay * averageFare
                    val monthlyGross = dailyGross * 26 // 26 working days in a month

                    // Competitor pays rider approx 72% of fare
                    val competitorMonthlyEarnings = monthlyGross * 0.72
                    // Awadh Express pays rider 95% of fare
                    val awadhMonthlyEarnings = monthlyGross * 0.95
                    val netMonthlyExtra = awadhMonthlyEarnings - competitorMonthlyEarnings

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Other Apps Monthly Pay (Porter/Zomato):", style = MaterialTheme.typography.bodyMedium)
                            Text("₹${Math.round(competitorMonthlyEarnings)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Awadh Express Monthly Pay (Only 5% Cut):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("₹${Math.round(awadhMonthlyEarnings)}", fontWeight = FontWeight.Black, color = Color(0xFF388E3C), style = MaterialTheme.typography.titleMedium)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Rider Extra Income / Month:",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "+₹${Math.round(netMonthlyExtra)} / Month!",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "This pays for school fees, better rent & fuel! 👨‍👩‍👧‍👦",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Rate Comparison Chart
        item {
            Text(
                text = "Market Commission Comparison",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ComparisonRow(label = "Platform Commission", other = "25% - 30%", awadh = "5% Flat", highlight = true)
                    ComparisonRow(label = "Customer Platform/Handling Fee", other = "₹15 - ₹35", awadh = "₹0 (No surcharge)", highlight = true)
                    ComparisonRow(label = "Peak-Hour Surge Charges", other = "Yes (Up to 2x)", awadh = "Never", highlight = false)
                    ComparisonRow(label = "Rider Payout Split", other = "70% to Rider", awadh = "95% to Rider", highlight = true)
                    ComparisonRow(label = "Weekly Cash Out", other = "Takes 3 days", awadh = "Instant (UPI)", highlight = false)
                }
            }
        }

        // Reset data button
        item {
            OutlinedButton(
                onClick = { viewModel.resetAllAppletData() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear Order Histories & Databases")
            }
        }
    }
}

@Composable
fun ComparisonRow(
    label: String,
    other: String,
    awadh: String,
    highlight: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1.2f)
        )

        Row(
            modifier = Modifier.weight(1.8f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = other,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = awadh,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                color = Color(0xFF388E3C),
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
