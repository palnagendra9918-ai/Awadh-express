package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LucknowNode
import com.example.ui.MainViewModel
import com.example.ui.OrderStatus
import com.example.ui.OrderType
import com.example.ui.Restaurant
import com.example.ui.FoodItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 for Logistics, 1 for Restaurant

    val locations = viewModel.locations
    val currentLogisticsPickup by viewModel.selectedLogisticsPickup.collectAsState()
    val currentLogisticsDrop by viewModel.selectedLogisticsDrop.collectAsState()
    val currentVehicle by viewModel.selectedVehicleType.collectAsState()

    val restaurants = viewModel.restaurants
    val selectedRest by viewModel.selectedRestaurant.collectAsState()
    val cart by viewModel.foodCart.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Hero Section with Welcome Text
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = "Muskuraiye, Aap Lucknow Mein Hain! 😊",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Lucknow's fastest & cheapest logistics & food delivery.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Icon(
                    imageVector = Icons.Filled.DirectionsBike,
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.CenterEnd)
                        .graphicsLayer { alpha = 0.2f }
                )
            }
        }

        // Toggle Tabs (Logistics vs Food)
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Logistics (सामान भेजना)", fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Restaurant, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Food (खाना मंगाना)", fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }
        }

        if (selectedTab == 0) {
            // LOGISTICS VIEW
            item {
                Text(
                    text = "Select Route & Vehicle in Lucknow",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Route selectors card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Pickup Node Selector
                        Text("Pickup Point (सामान उठाने की जगह)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        var pickupExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = pickupExpanded,
                            onExpandedChange = { pickupExpanded = !pickupExpanded }
                        ) {
                            OutlinedTextField(
                                value = "${currentLogisticsPickup.nameEn} (${currentLogisticsPickup.nameHi})",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pickupExpanded) },
                                leadingIcon = { Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = Color(0xFF4CAF50)) }
                            )
                            ExposedDropdownMenu(
                                expanded = pickupExpanded,
                                onDismissRequest = { pickupExpanded = false }
                            ) {
                                locations.forEach { loc ->
                                    DropdownMenuItem(
                                        text = { Text("${loc.nameEn} - ${loc.nameHi} (${loc.landmark})") },
                                        onClick = {
                                            viewModel.selectedLogisticsPickup.value = loc
                                            pickupExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Drop Node Selector
                        Text("Drop Point (सामान पहुँचाने की जगह)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        var dropExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = dropExpanded,
                            onExpandedChange = { dropExpanded = !dropExpanded }
                        ) {
                            OutlinedTextField(
                                value = "${currentLogisticsDrop.nameEn} (${currentLogisticsDrop.nameHi})",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropExpanded) },
                                leadingIcon = { Icon(imageVector = Icons.Filled.Flag, contentDescription = null, tint = Color(0xFFE53935)) }
                            )
                            ExposedDropdownMenu(
                                expanded = dropExpanded,
                                onDismissRequest = { dropExpanded = false }
                            ) {
                                locations.forEach { loc ->
                                    DropdownMenuItem(
                                        text = { Text("${loc.nameEn} - ${loc.nameHi} (${loc.landmark})") },
                                        onClick = {
                                            viewModel.selectedLogisticsDrop.value = loc
                                            dropExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Vehicle Selection
            item {
                Text(
                    text = "Select Sasta Transport",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                val pricingBike = viewModel.calculateLogisticsPricing(currentLogisticsPickup, currentLogisticsDrop, "bike")
                val pricingAuto = viewModel.calculateLogisticsPricing(currentLogisticsPickup, currentLogisticsDrop, "auto")
                val pricingTruck = viewModel.calculateLogisticsPricing(currentLogisticsPickup, currentLogisticsDrop, "truck")

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Bike Option
                    VehicleCard(
                        name = "Bike (Eco Delivery)",
                        hindiName = "मोटरसाइकिल",
                        icon = Icons.Filled.DirectionsBike,
                        capacity = "Up to 20 Kg",
                        distance = pricingBike.distanceKm,
                        ourPrice = pricingBike.customerFare,
                        compPrice = pricingBike.competitorFare,
                        isSelected = currentVehicle == "bike",
                        onClick = { viewModel.selectedVehicleType.value = "bike" }
                    )

                    // Auto Option
                    VehicleCard(
                        name = "Auto (Medium Loader)",
                        hindiName = "ऑटो रिक्शा loader",
                        icon = Icons.Filled.ElectricBike,
                        capacity = "Up to 300 Kg",
                        distance = pricingAuto.distanceKm,
                        ourPrice = pricingAuto.customerFare,
                        compPrice = pricingAuto.competitorFare,
                        isSelected = currentVehicle == "auto",
                        onClick = { viewModel.selectedVehicleType.value = "auto" }
                    )

                    // Tata Ace Option
                    VehicleCard(
                        name = "Chota Hathi (Tata Ace)",
                        hindiName = "छोटा हाथी (टाटा एस)",
                        icon = Icons.Filled.LocalShipping,
                        capacity = "Up to 800 Kg",
                        distance = pricingTruck.distanceKm,
                        ourPrice = pricingTruck.customerFare,
                        compPrice = pricingTruck.competitorFare,
                        isSelected = currentVehicle == "truck",
                        onClick = { viewModel.selectedVehicleType.value = "truck" }
                    )
                }
            }

            // Booking Button
            item {
                val priceInfo = viewModel.calculateLogisticsPricing(currentLogisticsPickup, currentLogisticsDrop, currentVehicle)

                Button(
                    onClick = { viewModel.placeOrder(OrderType.LOGISTICS) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = currentLogisticsPickup.id != currentLogisticsDrop.id
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentLogisticsPickup.id == currentLogisticsDrop.id) "Choose Different Drop Point" else "Book Awadh Express Sasta Ride",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (currentLogisticsPickup.id != currentLogisticsDrop.id) {
                            Text(
                                text = "₹${priceInfo.customerFare}",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        } else {
            // RESTAURANT / FOOD VIEW
            item {
                Text(
                    text = "Famous Food Outlets of Lucknow",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Horizontal restaurant list
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(restaurants) { rest ->
                        val isSelected = selectedRest.id == rest.id
                        Card(
                            modifier = Modifier
                                .width(180.dp)
                                .clickable { viewModel.selectedRestaurant.value = rest },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Restaurant,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(14.dp))
                                        Text("${rest.rating}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = rest.name,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = rest.cuisine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = rest.locationId.capitalize(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Menu label
            item {
                Text(
                    text = "Menu of ${selectedRest.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Menu Items List
            items(selectedRest.menu) { item ->
                val quantityInCart = cart[item] ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Circle,
                                    contentDescription = null,
                                    tint = if (item.category == "Bread") Color(0xFFFF9800) else Color(0xFFE53935),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("₹${item.price}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        }

                        if (quantityInCart > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(onClick = { viewModel.removeFromCart(item) }) {
                                    Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Remove")
                                }
                                Text("$quantityInCart", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.addToCart(item) }) {
                                    Icon(Icons.Filled.AddCircle, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        } else {
                            Button(
                                onClick = { viewModel.addToCart(item) },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }
                }
            }

            // Cart Summary Card (if Cart is not empty)
            if (cart.isNotEmpty()) {
                item {
                    val priceInfo = viewModel.calculateFoodPricing(selectedRest, cart)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Food Items Subtotal:", style = MaterialTheme.typography.bodyMedium)
                                Text("₹${priceInfo.foodSubtotal}", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Awadh Sasta Delivery Fee:", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF388E3C), fontWeight = FontWeight.Bold)
                                Text("₹${priceInfo.awadhDeliveryCharge}", fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                            }
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Competitor App Total (Swiggy/Zomato):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                Text("₹${priceInfo.competitorTotal}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Awadh Express Total:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("₹${priceInfo.customerTotal}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xE0388E3C))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lucknow local special! You are saving ₹${Math.round(priceInfo.competitorTotal - priceInfo.customerTotal)} on delivery charges! 😍",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Place Food Order Button
                item {
                    val priceInfo = viewModel.calculateFoodPricing(selectedRest, cart)
                    Button(
                        onClick = { viewModel.placeOrder(OrderType.FOOD) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Place Food Order (चेकआउट)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleCard(
    name: String,
    hindiName: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    capacity: String,
    distance: Double,
    ourPrice: Double,
    compPrice: Double,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF2C323F)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "$name ($hindiName)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$capacity", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${distance} km", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹$ourPrice",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Porter: ₹$compPrice",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
                Text(
                    text = "Save ₹${Math.round(compPrice - ourPrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF388E3C),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
