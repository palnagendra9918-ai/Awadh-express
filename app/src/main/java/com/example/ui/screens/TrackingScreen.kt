package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.OrderStatus
import com.example.ui.OrderType

@Composable
fun TrackingScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val orderStatus by viewModel.orderStatus.collectAsState()
    val activeOrderType by viewModel.activeOrderType.collectAsState()

    val pickupNode by viewModel.pickupNode.collectAsState()
    val dropNode by viewModel.dropNode.collectAsState()

    val riderName by viewModel.riderName.collectAsState()
    val riderPhone by viewModel.riderPhone.collectAsState()
    val etaMinutes by viewModel.etaMinutes.collectAsState()

    val activeCustomerFare by viewModel.activeCustomerFare.collectAsState()
    val activeCompetitorFare by viewModel.activeCompetitorFare.collectAsState()
    val activeRiderEarnings by viewModel.activeRiderEarnings.collectAsState()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Live Status + ETA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val statusText = when (orderStatus) {
                        OrderStatus.MATCHING -> "Finding Sasta Rider... 🔍"
                        OrderStatus.ACCEPTED -> "Rider Matched! 🤝"
                        OrderStatus.PICKUP -> "Rider heading to Pickup 🏍️"
                        OrderStatus.DELIVERING -> "Out for Delivery! 🚀"
                        OrderStatus.COMPLETED -> "Delivered Successfully! 🎉"
                        else -> "Processing..."
                    }
                    Text(
                        text = statusText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Order ID: #LKO-${(100000..999999).random()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (orderStatus != OrderStatus.COMPLETED) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ETA: ${etaMinutes} mins",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar / Step Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackingStep(label = "Booked", isActive = true, isCompleted = orderStatus != OrderStatus.MATCHING)
                TrackingConnector(isCompleted = orderStatus != OrderStatus.MATCHING)
                TrackingStep(label = "Matched", isActive = orderStatus != OrderStatus.MATCHING, isCompleted = orderStatus != OrderStatus.MATCHING && orderStatus != OrderStatus.ACCEPTED)
                TrackingConnector(isCompleted = orderStatus == OrderStatus.PICKUP || orderStatus == OrderStatus.DELIVERING || orderStatus == OrderStatus.COMPLETED)
                TrackingStep(label = "Pickup", isActive = orderStatus == OrderStatus.PICKUP, isCompleted = orderStatus == OrderStatus.DELIVERING || orderStatus == OrderStatus.COMPLETED)
                TrackingConnector(isCompleted = orderStatus == OrderStatus.DELIVERING || orderStatus == OrderStatus.COMPLETED)
                TrackingStep(label = "Delivered", isActive = orderStatus == OrderStatus.COMPLETED, isCompleted = orderStatus == OrderStatus.COMPLETED)
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Live GPS coordinate tracking box (Requirement: "live location cutsmar or delivery raiders dono ki update ho")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Real-Time GPS Location Stream", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50)) // Pulsing green dot
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Rider Location:", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = if (orderStatus == OrderStatus.MATCHING) "Waiting for Rider..." else viewModel.getRiderLatLongString(),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Customer Drop Location:", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "26.8467° N, 80.9462° E", // default Hazratganj/Lucknow
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Rider Assigned Details
            if (orderStatus != OrderStatus.MATCHING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD54F)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF1E1E1E))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(riderName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text(riderPhone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { /* Simulated call */ },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Call Rider", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))
            }

            // Fare breakdown comparing we are "Sasta Or Rider ki kamai jyada"
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Why Awadh Express is the better choice:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("You paid:", style = MaterialTheme.typography.bodySmall)
                        Text("₹$activeCustomerFare", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Other apps charge:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        Text("₹$activeCompetitorFare", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Your savings:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF388E3C))
                        Text("₹${Math.round(activeCompetitorFare - activeCustomerFare)} Saved!", fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rider keeps (95% payout):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Text("₹$activeRiderEarnings", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Button (Back or Cancel)
            Button(
                onClick = { viewModel.cancelOrResetOrder() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (orderStatus == OrderStatus.COMPLETED) Color(0xFF388E3C) else MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (orderStatus == OrderStatus.COMPLETED) "Done! Place New Order" else "Cancel Booking (रद्द करें)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TrackingStep(
    label: String,
    isActive: Boolean,
    isCompleted: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCompleted -> Color(0xFF388E3C)
                        isActive -> MaterialTheme.colorScheme.primary
                        else -> Color.Gray.copy(alpha = 0.5f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive || isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TrackingConnector(
    isCompleted: Boolean
) {
    Box(
        modifier = Modifier
            .width(36.dp)
            .height(4.dp)
            .background(if (isCompleted) Color(0xFF388E3C) else Color.Gray.copy(alpha = 0.3f))
    )
}
