package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LucknowGeo
import com.example.data.LucknowNode
import com.example.data.database.AppDatabase
import com.example.data.database.CompletedOrder
import com.example.data.repository.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppMode {
    CUSTOMER, RIDER, IMPACT
}

enum class OrderType {
    LOGISTICS, FOOD
}

enum class OrderStatus {
    IDLE, MATCHING, ACCEPTED, PICKUP, DELIVERING, COMPLETED
}

data class FoodItem(
    val id: String,
    val name: String,
    val price: Double,
    val category: String
)

data class Restaurant(
    val id: String,
    val name: String,
    val locationId: String,
    val cuisine: String,
    val menu: List<FoodItem>,
    val rating: Double
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = OrderRepository(db.completedOrderDao())

    // App Navigation Mode
    private val _currentMode = MutableStateFlow(AppMode.CUSTOMER)
    val currentMode: StateFlow<AppMode> = _currentMode.asStateFlow()

    // Database Flows
    val completedOrders: StateFlow<List<CompletedOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalRiderEarnings: StateFlow<Double?> = repository.totalRiderEarnings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalCustomerSavings: StateFlow<Double?> = repository.totalCustomerSavings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Lucknow Geography
    val locations = LucknowGeo.locations

    // Famous Food Outlets
    val restaurants = listOf(
        Restaurant(
            id = "tunday",
            name = "Tunday Kababi",
            locationId = "aminabad",
            cuisine = "Galouti Kababs & Mughlai Cuisine",
            rating = 4.8,
            menu = listOf(
                FoodItem("t1", "Special Galouti Kabab (4 Pcs)", 220.0, "Kebab"),
                FoodItem("t2", "Mughlai Paratha (Special)", 40.0, "Bread"),
                FoodItem("t3", "Awadhi Mutton Biryani", 280.0, "Biryani")
            )
        ),
        Restaurant(
            id = "royal",
            name = "Royal Cafe",
            locationId = "hazratganj",
            cuisine = "Famous Basket Chaat & Sweets",
            rating = 4.6,
            menu = listOf(
                FoodItem("r1", "Lucknowi Basket Chaat", 180.0, "Chaat"),
                FoodItem("r2", "Palak Patta Chaat", 120.0, "Chaat"),
                FoodItem("r3", "Chole Bhature (Signature)", 140.0, "Meal")
            )
        ),
        Restaurant(
            id = "dastarkhwan",
            name = "Dastarkhwan",
            locationId = "hazratganj",
            cuisine = "Mughlai Shami & Chicken Specialties",
            rating = 4.5,
            menu = listOf(
                FoodItem("d1", "Awadhi Chicken Masala", 240.0, "Curry"),
                FoodItem("d2", "Ulta Tawa Paratha", 30.0, "Bread"),
                FoodItem("d3", "Mutton Shami Kebab", 160.0, "Kebab")
            )
        ),
        Restaurant(
            id = "idris",
            name = "Idris Biryani",
            locationId = "chowk",
            cuisine = "Legacy Mutton Dum Biryani",
            rating = 4.7,
            menu = listOf(
                FoodItem("i1", "Chowk Mutton Biryani (Half)", 160.0, "Biryani"),
                FoodItem("i2", "Chowk Mutton Biryani (Full)", 290.0, "Biryani"),
                FoodItem("i3", "Shirmal (Sweet Saffron Bread)", 50.0, "Bread")
            )
        )
    )

    // Current Logistics Selection
    val selectedLogisticsPickup = MutableStateFlow(locations[3]) // Charbagh default
    val selectedLogisticsDrop = MutableStateFlow(locations[0]) // Hazratganj default
    val selectedVehicleType = MutableStateFlow("bike") // bike, auto, truck

    // Current Restaurant/Food Selection
    val selectedRestaurant = MutableStateFlow(restaurants[0])
    val foodCart = MutableStateFlow<Map<FoodItem, Int>>(emptyMap())

    // Active Simulation Order State
    private val _orderStatus = MutableStateFlow(OrderStatus.IDLE)
    val orderStatus: StateFlow<OrderStatus> = _orderStatus.asStateFlow()

    private val _activeOrderType = MutableStateFlow(OrderType.LOGISTICS)
    val activeOrderType: StateFlow<OrderType> = _activeOrderType.asStateFlow()

    // Tracking Info
    private val _pickupNode = MutableStateFlow<LucknowNode?>(null)
    val pickupNode: StateFlow<LucknowNode?> = _pickupNode.asStateFlow()

    private val _dropNode = MutableStateFlow<LucknowNode?>(null)
    val dropNode: StateFlow<LucknowNode?> = _dropNode.asStateFlow()

    private val _riderName = MutableStateFlow("Awadh Rider Sunil")
    val riderName: StateFlow<String> = _riderName.asStateFlow()

    private val _riderPhone = MutableStateFlow("+91 99182 XXXX")
    val riderPhone: StateFlow<String> = _riderPhone.asStateFlow()

    // Live coordinates
    private val _riderX = MutableStateFlow(0f)
    val riderX: StateFlow<Float> = _riderX.asStateFlow()

    private val _riderY = MutableStateFlow(0f)
    val riderY: StateFlow<Float> = _riderY.asStateFlow()

    private val _etaMinutes = MutableStateFlow(0)
    val etaMinutes: StateFlow<Int> = _etaMinutes.asStateFlow()

    // Fares for current active order
    private val _activeCustomerFare = MutableStateFlow(0.0)
    val activeCustomerFare: StateFlow<Double> = _activeCustomerFare.asStateFlow()

    private val _activeCompetitorFare = MutableStateFlow(0.0)
    val activeCompetitorFare: StateFlow<Double> = _activeCompetitorFare.asStateFlow()

    private val _activeRiderEarnings = MutableStateFlow(0.0)
    val activeRiderEarnings: StateFlow<Double> = _activeRiderEarnings.asStateFlow()

    private val _activeCompetitorRiderEarnings = MutableStateFlow(0.0)
    val activeCompetitorRiderEarnings: StateFlow<Double> = _activeCompetitorRiderEarnings.asStateFlow()

    // Simulation Job
    private var simulationJob: Job? = null

    // Rider Mode online status
    val isRiderOnline = MutableStateFlow(true)
    private val _riderCurrentLocation = MutableStateFlow(locations[0]) // Starts in Hazratganj
    val riderCurrentLocation: StateFlow<LucknowNode> = _riderCurrentLocation.asStateFlow()

    // Set App Mode
    fun setMode(mode: AppMode) {
        _currentMode.value = mode
    }

    // Cart operations
    fun addToCart(item: FoodItem) {
        val current = foodCart.value.toMutableMap()
        current[item] = (current[item] ?: 0) + 1
        foodCart.value = current
    }

    fun removeFromCart(item: FoodItem) {
        val current = foodCart.value.toMutableMap()
        val count = current[item] ?: 0
        if (count > 1) {
            current[item] = count - 1
        } else {
            current.remove(item)
        }
        foodCart.value = current
    }

    fun clearCart() {
        foodCart.value = emptyMap()
    }

    // Pricing Calculator
    fun calculateLogisticsPricing(pickup: LucknowNode, drop: LucknowNode, vehicle: String): PricingResult {
        val distance = LucknowGeo.calculateDistanceKm(pickup, drop)

        val (awadhInfo, compInfo) = when (vehicle) {
            "bike" -> Triple(40.0, 8.0, 0.95) to Triple(55.0, 10.0, 0.70) // awadh base, awadh per-km, awadh rider split vs comp base, comp per-km, comp rider split
            "auto" -> Triple(100.0, 12.0, 0.95) to Triple(130.0, 15.0, 0.72)
            else -> Triple(300.0, 20.0, 0.95) to Triple(420.0, 26.0, 0.75) // Tata Ace / mini truck
        }

        val baseFare = awadhInfo.first
        val perKmRate = awadhInfo.second
        val awadhExpressRiderCut = awadhInfo.third

        val competitorBaseFare = compInfo.first
        val competitorPerKmRate = compInfo.second
        val competitorRiderCut = compInfo.third

        // Awadh Express calculation
        val awadhFare = baseFare + (perKmRate * distance)
        val roundedAwadhFare = Math.round(awadhFare).toDouble()
        val awadhRiderEarnings = Math.round(roundedAwadhFare * awadhExpressRiderCut).toDouble()

        // Competitor (Porter/Dunzo) calculation
        // Competitor also charges a "Handling Fee/Surge" of ₹15 to ₹25
        val compPlatformFee = 15.0
        val compFare = competitorBaseFare + (competitorPerKmRate * distance) + compPlatformFee
        val roundedCompFare = Math.round(compFare).toDouble()
        val compRiderEarnings = Math.round((roundedCompFare - compPlatformFee) * competitorRiderCut).toDouble()

        return PricingResult(
            customerFare = roundedAwadhFare,
            competitorFare = roundedCompFare,
            riderEarnings = awadhRiderEarnings,
            competitorRiderEarnings = compRiderEarnings,
            distanceKm = distance
        )
    }

    fun calculateFoodPricing(restaurant: Restaurant, cart: Map<FoodItem, Int>): FoodPricingResult {
        val foodTotal = cart.entries.sumOf { it.key.price * it.value }

        // Find distance from restaurant to drop (let's assume customer drop is default Hazratganj or Charbagh)
        val restNode = locations.find { it.id == restaurant.locationId } ?: locations[0]
        val dropNode = locations.find { it.id == "hazratganj" } ?: locations[0]
        val distance = LucknowGeo.calculateDistanceKm(restNode, dropNode)

        // Delivery fee
        // Competitor: ₹45 base + ₹10 surge + ₹15 GST/Handling = ₹70 delivery charge. Rider gets only ₹20!
        // Awadh Express: ₹25 base + ₹5 flat packaging = ₹30 total delivery charge. Rider gets ₹28.5 (95% of delivery fee)!
        val awadhDeliveryFee = 25.0 + (distance * 2.0)
        val roundedAwadhDeliveryFee = Math.round(awadhDeliveryFee).toDouble()
        val awadhTotal = foodTotal + roundedAwadhDeliveryFee
        val awadhRiderEarnings = Math.round(roundedAwadhDeliveryFee * 0.95).toDouble()

        val competitorDeliveryCharges = 50.0 + (distance * 4.0) + 20.0 // surge and taxes
        val roundedCompDeliveryCharges = Math.round(competitorDeliveryCharges).toDouble()
        val compTotal = foodTotal + roundedCompDeliveryCharges
        // Zomato/Swiggy pays rider very low flat fee, approx ₹25
        val compRiderEarnings = 25.0 + (distance * 1.5)
        val roundedCompRiderEarnings = Math.round(compRiderEarnings).toDouble()

        return FoodPricingResult(
            foodSubtotal = foodTotal,
            awadhDeliveryCharge = roundedAwadhDeliveryFee,
            competitorDeliveryCharge = roundedCompDeliveryCharges,
            customerTotal = awadhTotal,
            competitorTotal = compTotal,
            riderEarnings = awadhRiderEarnings,
            competitorRiderEarnings = roundedCompRiderEarnings,
            distanceKm = distance
        )
    }

    // Start Customer Booking
    fun placeOrder(type: OrderType) {
        if (_orderStatus.value != OrderStatus.IDLE) return

        _activeOrderType.value = type
        _orderStatus.value = OrderStatus.MATCHING

        // Calculate specific pricing
        if (type == OrderType.LOGISTICS) {
            val pickup = selectedLogisticsPickup.value
            val drop = selectedLogisticsDrop.value
            _pickupNode.value = pickup
            _dropNode.value = drop

            val price = calculateLogisticsPricing(pickup, drop, selectedVehicleType.value)
            _activeCustomerFare.value = price.customerFare
            _activeCompetitorFare.value = price.competitorFare
            _activeRiderEarnings.value = price.riderEarnings
            _activeCompetitorRiderEarnings.value = price.competitorRiderEarnings
        } else {
            val rest = selectedRestaurant.value
            val restNode = locations.find { it.id == rest.locationId } ?: locations[0]
            val drop = locations.find { it.id == "hazratganj" } ?: locations[0] // default drop for food
            _pickupNode.value = restNode
            _dropNode.value = drop

            val price = calculateFoodPricing(rest, foodCart.value)
            _activeCustomerFare.value = price.customerTotal
            _activeCompetitorFare.value = price.competitorTotal
            _activeRiderEarnings.value = price.riderEarnings
            _activeCompetitorRiderEarnings.value = price.competitorRiderEarnings
        }

        // Random rider name
        val riders = listOf("Awadh Rider Sunil", "Ramesh Kumar Sahu", "Lko Swift Amit", "Praveen Yadav", "Mohammad Imran")
        _riderName.value = riders.random()
        _riderPhone.value = "+91 99182 " + (1000..9999).random().toString()

        // Start order matching simulation
        startOrderMatchingSimulation()
    }

    private fun startOrderMatchingSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            // Wait in MATCHING
            delay(2500)
            _orderStatus.value = OrderStatus.ACCEPTED

            // Rider starts from a nearby random node
            val startNode = locations.filter { it.id != _pickupNode.value?.id }.random()
            _riderX.value = startNode.x
            _riderY.value = startNode.y

            delay(1500)
            _orderStatus.value = OrderStatus.PICKUP

            // Route from startNode to PickupNode
            val routeToPickup = LucknowGeo.findPath(startNode.id, _pickupNode.value?.id ?: "hazratganj")
            animateRiderAlongRoute(routeToPickup) {
                // Arrived at Pickup
                _orderStatus.value = OrderStatus.DELIVERING
                _riderCurrentLocation.value = _pickupNode.value ?: locations[0]

                viewModelScope.launch {
                    delay(1500) // loading items / food preparation
                    // Route from Pickup to Drop
                    val routeToDrop = LucknowGeo.findPath(_pickupNode.value?.id ?: "hazratganj", _dropNode.value?.id ?: "charbagh")
                    animateRiderAlongRoute(routeToDrop) {
                        // Arrived at destination / Delivery Complete!
                        _orderStatus.value = OrderStatus.COMPLETED
                        _riderCurrentLocation.value = _dropNode.value ?: locations[0]

                        // Write to local database (persistence)
                        saveActiveOrderToDatabase()
                    }
                }
            }
        }
    }

    // Direct simulation step-by-step for Rider Mode (Manual Rider Mode!)
    fun riderAcceptJob() {
        if (_orderStatus.value != OrderStatus.MATCHING) return
        _orderStatus.value = OrderStatus.ACCEPTED
    }

    fun riderArrivePickup() {
        if (_orderStatus.value != OrderStatus.ACCEPTED) return
        _orderStatus.value = OrderStatus.PICKUP
        _riderX.value = _pickupNode.value?.x ?: 500f
        _riderY.value = _pickupNode.value?.y ?: 500f
    }

    fun riderStartDelivery() {
        if (_orderStatus.value != OrderStatus.PICKUP) return
        _orderStatus.value = OrderStatus.DELIVERING
    }

    fun riderCompleteDelivery() {
        if (_orderStatus.value != OrderStatus.DELIVERING) return
        _orderStatus.value = OrderStatus.COMPLETED
        _riderX.value = _dropNode.value?.x ?: 500f
        _riderY.value = _dropNode.value?.y ?: 500f
        saveActiveOrderToDatabase()
    }

    private fun saveActiveOrderToDatabase() {
        viewModelScope.launch {
            val pickupLabel = _pickupNode.value?.let { "${it.nameEn} (${it.nameHi})" } ?: "Lucknow Hub"
            val dropLabel = _dropNode.value?.let { "${it.nameEn} (${it.nameHi})" } ?: "Hazratganj"

            val detail = if (_activeOrderType.value == OrderType.LOGISTICS) {
                val vehicleFormatted = when (selectedVehicleType.value) {
                    "bike" -> "Bike (Eco Logistic)"
                    "auto" -> "Auto (Medium Loader)"
                    else -> "Chota Hathi (Tata Ace)"
                }
                "Logistics via $vehicleFormatted"
            } else {
                val restName = selectedRestaurant.value.name
                val totalItems = foodCart.value.values.sum()
                "Food Delivery from $restName ($totalItems items)"
            }

            val dbOrder = CompletedOrder(
                orderType = _activeOrderType.value.name,
                pickupLocation = pickupLabel,
                dropLocation = dropLabel,
                detailText = detail,
                customerFare = _activeCustomerFare.value,
                competitorFare = _activeCompetitorFare.value,
                riderEarnings = _activeRiderEarnings.value,
                competitorRiderEarnings = _activeCompetitorRiderEarnings.value
            )

            repository.insertOrder(dbOrder)
        }
    }

    private suspend fun animateRiderAlongRoute(route: List<LucknowNode>, onArrival: () -> Unit) {
        if (route.isEmpty()) {
            onArrival()
            return
        }

        val totalPoints = mutableListOf<Pair<Float, Float>>()
        // Create small steps between nodes for smooth animation
        for (i in 0 until route.size - 1) {
            val n1 = route[i]
            val n2 = route[i + 1]
            val steps = 15 // smooth transition steps
            for (s in 0..steps) {
                val ratio = s.toFloat() / steps
                val x = n1.x + (n2.x - n1.x) * ratio
                val y = n1.y + (n2.y - n1.y) * ratio
                totalPoints.add(Pair(x, y))
            }
        }

        // Run animation
        var step = 0
        while (step < totalPoints.size) {
            val pt = totalPoints[step]
            _riderX.value = pt.first
            _riderY.value = pt.second

            // Update remaining minutes/ETA
            val stepsLeft = totalPoints.size - step
            _etaMinutes.value = (stepsLeft / 5) + 1

            delay(150) // 150ms per animation step
            step++
        }

        onArrival()
    }

    // Cancel order or reset order to idle
    fun cancelOrResetOrder() {
        simulationJob?.cancel()
        _orderStatus.value = OrderStatus.IDLE
        clearCart()
    }

    // Clear history and metrics
    fun resetAllAppletData() {
        viewModelScope.launch {
            repository.clearAllOrders()
            cancelOrResetOrder()
        }
    }

    // Rider simulator coordinates
    fun getRiderLatLongString(): String {
        val lat = 26.8000 + (_riderY.value / 1000.0) * 0.1000
        val lng = 80.8800 + (_riderX.value / 1000.0) * 0.1200
        return String.format("%.5° N, %.5° E", lat, lng)
    }

    fun getPickupLatLongString(): String {
        val node = _pickupNode.value ?: locations[0]
        val lat = 26.8000 + (node.y / 1000.0) * 0.1000
        val lng = 80.8800 + (node.x / 1000.0) * 0.1200
        return String.format("%.5° N, %.5° E", lat, lng)
    }
}

data class PricingResult(
    val customerFare: Double,
    val competitorFare: Double,
    val riderEarnings: Double,
    val competitorRiderEarnings: Double,
    val distanceKm: Double
)

data class FoodPricingResult(
    val foodSubtotal: Double,
    val awadhDeliveryCharge: Double,
    val competitorDeliveryCharge: Double,
    val customerTotal: Double,
    val competitorTotal: Double,
    val riderEarnings: Double,
    val competitorRiderEarnings: Double,
    val distanceKm: Double
)
