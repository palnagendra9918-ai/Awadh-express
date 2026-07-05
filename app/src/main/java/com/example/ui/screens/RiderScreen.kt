package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun RiderScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val isOnline by viewModel.isRiderOnline.collectAsState()
    val completedOrders by viewModel.completedOrders.collectAsState()
    val totalEarnings by viewModel.totalRiderEarnings.collectAsState()
    val orderStatus by viewModel.orderStatus.collectAsState()
    val activeOrderType by viewModel.activeOrderType.collectAsState()

    val riderX by viewModel.riderX.collectAsState()
    val riderY by viewModel.riderY.collectAsState()
    val etaMinutes by viewModel.etaMinutes.collectAsState()

    val pickupNode by viewModel.pickupNode.collectAsState()
    val dropNode by viewModel.dropNode.collectAsState()

    val activeCustomerFare by viewModel.activeCustomerFare.collectAsState()
    val activeRiderEarnings by viewModel.activeRiderEarnings.collectAsState()
    val activeCompetitorRiderEarnings by viewModel.activeCompetitorRiderEarnings.collectAsState()

    val riderLocation by viewModel.riderCurrentLocation.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Online / Offline Switch
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOnline) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) Color(0xFF4CAF50) else Color(0xFFE53935))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isOnline) "ONLINE (ड्यूटी चालू)" else "OFFLINE (ड्यूटी बंद)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = if (isOnline) "Receiving sasta booking offers near ${riderLocation.nameEn}." else "Go online to receive jobs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = isOnline,
                        onCheckedChange = { viewModel.isRiderOnline.value = it }
                    )
                }
            }
        }

        // Rider Statistics Dashboard (Sasta App = More earnings!)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rider Kamaai Dashboard (आपकी कमाई)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("Total Earnings", style = MaterialTheme.typography.bodySmall)
                            Text("₹${totalEarnings ?: 0.0}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF388E3C))
                        }
                        VerticalDivider(modifier = Modifier.height(48.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Completed", style = MaterialTheme.typography.bodySmall)
                            Text("${completedOrders.size}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium)
                        }
                        VerticalDivider(modifier = Modifier.height(48.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            // Calculate extra earnings compared to standard Porter/Swiggy commission cuts
                            val standardCommissionRate = 0.25 // competitor average commission is 25%
                            // Extra money earned = (Actual Earnings - Competitor Earnings)
                            val extraEarnings = completedOrders.sumOf { it.riderEarnings - it.competitorRiderEarnings }
                            Text("Extra Kamai (बचत)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text("+₹${Math.round(extraEarnings)}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "💡 Awadh Express only takes a 5% commission! Other logistics apps (Porter, Dunzo) charge 25% commission. You keep 95% of the customer fare! 🚀",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Active Delivery Job Panel
        if (isOnline) {
            item {
                Text(
                    text = "Current Booking Status",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (orderStatus == OrderStatus.IDLE) {
                // If IDLE, show option to self-simulate order for testing!
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.DirectionsBike,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No active Lucknow bookings. Switch to 'Customer' tab to place an order, or tap below to instantly generate a demo order!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    // Set default nodes for demo
                                    viewModel.selectedLogisticsPickup.value = viewModel.locations[2] // Chowk
                                    viewModel.selectedLogisticsDrop.value = viewModel.locations[4] // Gomti Nagar
                                    viewModel.placeOrder(OrderType.LOGISTICS)
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Demo Order (Chowk to Gomti Nagar)")
                            }
                        }
                    }
                }
            } else {
                // ACTIVE ORDER RUNNING
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Badge(
                                    containerColor = when (orderStatus) {
                                        OrderStatus.MATCHING -> Color(0xFFFF9800)
                                        OrderStatus.ACCEPTED -> Color(0xFF2196F3)
                                        OrderStatus.PICKUP -> Color(0xFF9C27B0)
                                        OrderStatus.DELIVERING -> Color(0xFF4CAF50)
                                        else -> Color.Gray
                                    }
                                ) {
                                    Text(
                                        text = orderStatus.name,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "Rider Payout: ₹$activeRiderEarnings",
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF388E3C),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Locations Detail
                            Row(verticalAlignment = Alignment.Top) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(24.dp)) {
                                    Icon(Icons.Filled.RadioButtonChecked, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                                    Box(modifier = Modifier
                                        .width(2.dp)
                                        .height(32.dp)
                                        .background(Color.Gray))
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("PICKUP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text("${pickupNode?.nameEn} (${pickupNode?.nameHi})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(pickupNode?.landmark ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text("DROP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text("${dropNode?.nameEn} (${dropNode?.nameHi})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(dropNode?.landmark ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp))

                            // Interactive manual simulation buttons for testing
                            Text(
                                text = "Simulation Manual Controls:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.riderAcceptJob() },
                                    enabled = orderStatus == OrderStatus.MATCHING,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Accept")
                                }
                                Button(
                                    onClick = { viewModel.riderArrivePickup() },
                                    enabled = orderStatus == OrderStatus.ACCEPTED,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Pickup")
                                }
                                Button(
                                    onClick = { viewModel.riderStartDelivery() },
                                    enabled = orderStatus == OrderStatus.PICKUP,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Deliver")
                                }
                                Button(
                                    onClick = { viewModel.riderCompleteDelivery() },
                                    enabled = orderStatus == OrderStatus.DELIVERING,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Finish")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Live Rider Coordinates: ${viewModel.getRiderLatLongString()}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.secondary
                            )

                            if (orderStatus != OrderStatus.COMPLETED) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { viewModel.cancelOrResetOrder() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cancel Order Offer")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // OFFLINE VIEW
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "You are currently offline. Switch the toggle above to go Online and receive bookings in Lucknow!",
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Rider Earning History
        item {
            Text(
                text = "Earning History (पुरानी बुकिंग)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (completedOrders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No rides completed yet. Complete a ride to see it recorded here!",
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(completedOrders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (order.orderType == "LOGISTICS") Icons.Filled.LocalShipping else Icons.Filled.Fastfood,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (order.orderType == "LOGISTICS") "Logistics Job" else "Food Delivery",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "From: ${order.pickupLocation}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "To: ${order.dropLocation}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = order.detailText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+₹${order.riderEarnings}",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF388E3C)
                            )
                            Text(
                                text = "Other app: ₹${order.competitorRiderEarnings}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                            Text(
                                text = "Earned +₹${Math.round(order.riderEarnings - order.competitorRiderEarnings)} extra!",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
