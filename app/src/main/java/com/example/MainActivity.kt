package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppMode
import com.example.ui.MainViewModel
import com.example.ui.OrderStatus
import com.example.ui.components.LucknowMapView
import com.example.ui.screens.CustomerScreen
import com.example.ui.screens.ImpactScreen
import com.example.ui.screens.RiderScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                
                val currentMode by viewModel.currentMode.collectAsState()
                val orderStatus by viewModel.orderStatus.collectAsState()
                val activeOrderType by viewModel.activeOrderType.collectAsState()
                val pickupNode by viewModel.pickupNode.collectAsState()
                val dropNode by viewModel.dropNode.collectAsState()
                
                val riderX by viewModel.riderX.collectAsState()
                val riderY by viewModel.riderY.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Column(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            // High Density Brand Header & Earnings
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Rajesh Azad Profile Info Block
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "RA",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Rajesh Azad",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(Color(0xFF10B981)) // green online dot
                                            )
                                            Text(
                                                text = "Online • Lucknow",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF059669)
                                            )
                                        }
                                    }
                                }

                                // Today's Earnings Info Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFFEEF2FF)) // indigo-50
                                        .border(1.dp, Color(0xFFC7D2FE), RoundedCornerShape(16.dp)) // indigo-200
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Today's Earning",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF4F46E5) // Indigo-600
                                        )
                                        Text(
                                            "₹1,420.50",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF1E1B4B) // Indigo-950
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Awadh Express branding title line
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalShipping,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Awadh Express",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "High-Density Logistics",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Primary Navigation Tabs
                            TabRow(
                                selectedTabIndex = currentMode.ordinal,
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.primary,
                                indicator = { tabPositions ->
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[currentMode.ordinal]),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            ) {
                                Tab(
                                    selected = currentMode == AppMode.CUSTOMER,
                                    onClick = { viewModel.setMode(AppMode.CUSTOMER) },
                                    text = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 4.dp)) {
                                            Icon(
                                                imageVector = Icons.Filled.ShoppingCart,
                                                contentDescription = null,
                                                tint = if (currentMode == AppMode.CUSTOMER) MaterialTheme.colorScheme.primary else Color.Gray,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                "Customer",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (currentMode == AppMode.CUSTOMER) MaterialTheme.colorScheme.primary else Color.Gray
                                            )
                                        }
                                    }
                                )
                                Tab(
                                    selected = currentMode == AppMode.RIDER,
                                    onClick = { viewModel.setMode(AppMode.RIDER) },
                                    text = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 4.dp)) {
                                            Icon(
                                                imageVector = Icons.Filled.DirectionsBike,
                                                contentDescription = null,
                                                tint = if (currentMode == AppMode.RIDER) MaterialTheme.colorScheme.primary else Color.Gray,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                "Rider Mode",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (currentMode == AppMode.RIDER) MaterialTheme.colorScheme.primary else Color.Gray
                                            )
                                        }
                                    }
                                )
                                Tab(
                                    selected = currentMode == AppMode.IMPACT,
                                    onClick = { viewModel.setMode(AppMode.IMPACT) },
                                    text = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 4.dp)) {
                                            Icon(
                                                imageVector = Icons.Filled.Calculate,
                                                contentDescription = null,
                                                tint = if (currentMode == AppMode.IMPACT) MaterialTheme.colorScheme.primary else Color.Gray,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                "Sasta-Kyun?",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (currentMode == AppMode.IMPACT) MaterialTheme.colorScheme.primary else Color.Gray
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        // Check if an order is active
                        if (orderStatus != OrderStatus.IDLE) {
                            // ACTIVE ORDER: Show FULL live tracking layout
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1.2f)
                                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    // Live tracking Lucknow map
                                    LucknowMapView(
                                        modifier = Modifier.fillMaxSize(),
                                        riderX = riderX,
                                        riderY = riderY,
                                        orderStatus = orderStatus,
                                        activeOrderType = activeOrderType,
                                        pickupNode = pickupNode,
                                        dropNode = dropNode
                                    )

                                    // Floating reset button on map
                                    IconButton(
                                        onClick = { viewModel.cancelOrResetOrder() },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(16.dp)
                                            .background(Color(0xCC000000), RoundedCornerShape(12.dp))
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Close Map Tracking", tint = Color.White)
                                    }
                                }

                                // Bottom details sheet
                                TrackingScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            // IDLE: Show standard views with split map view
                            Column(modifier = Modifier.fillMaxSize()) {
                                if (currentMode != AppMode.IMPACT) {
                                    // Render map preview for Customer / Rider views to make map extremely prominent
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .padding(16.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                    ) {
                                        LucknowMapView(
                                            modifier = Modifier.fillMaxSize(),
                                            riderX = riderX,
                                            riderY = riderY,
                                            orderStatus = orderStatus,
                                            activeOrderType = activeOrderType,
                                            pickupNode = pickupNode,
                                            dropNode = dropNode
                                        )

                                        // Map Tag overlay indicating interactive preview
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(12.dp)
                                                .background(Color(0x80000000), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                "📍 Pinch-to-Zoom & Pan Lucknow Map",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Mode screen swap
                                when (currentMode) {
                                    AppMode.CUSTOMER -> CustomerScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AppMode.RIDER -> RiderScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AppMode.IMPACT -> ImpactScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
