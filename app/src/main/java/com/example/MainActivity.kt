package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOnPrimaryContainer
import com.example.ui.theme.DarkOnSecondaryContainer
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkPrimaryContainer
import com.example.ui.theme.DarkSecondaryContainer
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        ElegantFinanceApp()
      }
    }
  }
}

data class ActivityItem(
  val id: String,
  val symbol: String,
  val symbolColor: Color,
  val title: String,
  val time: String,
  val amount: String,
  val status: String,
  val isPositive: Boolean
)

@Composable
fun ElegantFinanceApp() {
  var selectedTab by remember { mutableStateOf("home") }
  var showDepositDialog by remember { mutableStateOf(false) }
  var showDetailsDialog by remember { mutableStateOf(false) }
  var portfolioBalance by remember { mutableStateOf(24850.42) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val initialActivities = remember {
    listOf(
      ActivityItem("1", "BTC", AccentGreen, "Bitcoin Purchased", "Today, 11:20 AM", "+0.042 BTC", "Successful", true),
      ActivityItem("2", "ETH", AccentBlue, "Ethereum Swap", "Yesterday, 4:45 PM", "-1.20 ETH", "Pending", false),
      ActivityItem("3", "SOL", Color(0xFFA855F7), "Solana Staked", "08 Aug, 2:15 PM", "+15.8 SOL", "Successful", true),
      ActivityItem("4", "ADA", Color(0xFF3B82F6), "Cardano Rewards", "07 Aug, 09:00 AM", "+120.0 ADA", "Successful", true)
    )
  }
  var activities by remember { mutableStateOf(initialActivities) }

  Scaffold(
    containerColor = DarkBackground,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    bottomBar = {
      ElegantBottomNav(
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it }
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(DarkBackground)
    ) {
      when (selectedTab) {
        "home" -> HomeScreen(
          balance = portfolioBalance,
          activities = activities,
          onDepositClick = { showDepositDialog = true },
          onDetailsClick = { showDetailsDialog = true },
          onQuickActionClick = { actionName ->
            scope.launch {
              snackbarHostState.showSnackbar("$actionName action selected")
            }
          }
        )
        "portfolio" -> PortfolioScreen(balance = portfolioBalance)
        "discover" -> DiscoverScreen()
        "settings" -> SettingsScreen()
      }

      if (showDepositDialog) {
        DepositDialog(
          onDismiss = { showDepositDialog = false },
          onDeposit = { amount ->
            portfolioBalance += amount
            activities = listOf(
              ActivityItem(
                id = System.currentTimeMillis().toString(),
                symbol = "USD",
                symbolColor = DarkPrimary,
                title = "USD Deposit",
                time = "Just now",
                amount = "+$${String.format("%.2f", amount)}",
                status = "Successful",
                isPositive = true
              )
            ) + activities
            showDepositDialog = false
            scope.launch {
              snackbarHostState.showSnackbar("Deposited $${String.format("%.2f", amount)} successfully")
            }
          }
        )
      }

      if (showDetailsDialog) {
        DetailsDialog(
          balance = portfolioBalance,
          onDismiss = { showDetailsDialog = false }
        )
      }
    }
  }
}

@Composable
fun HomeScreen(
  balance: Double,
  activities: List<ActivityItem>,
  onDepositClick: () -> Unit,
  onDetailsClick: () -> Unit,
  onQuickActionClick: (String) -> Unit
) {
  val statusBarPadding = WindowInsets.statusBars.asPaddingValues()

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(statusBarPadding.calculateTopPadding() + 8.dp))
      
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Good morning,",
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkTextPrimary
          )
          Text(
            text = "Alex Rivera",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = DarkPrimary
          )
        }
        
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .border(2.dp, DarkSurfaceBorder, CircleShape)
        ) {
          AsyncImage(
            model = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&q=80&w=100&h=100",
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Current Portfolio Hero Card
      Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = DarkPrimaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("portfolio_card")
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column {
              Text(
                text = "CURRENT PORTFOLIO",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = DarkOnPrimaryContainer.copy(alpha = 0.8f)
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "$${String.format("%,.2f", balance)}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = DarkOnPrimaryContainer
              )
            }

            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(DarkOnPrimaryContainer)
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = "+12.4%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPrimaryContainer
              )
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Button(
              onClick = onDepositClick,
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = DarkPrimary,
                contentColor = DarkOnSecondaryContainer
              ),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("deposit_button")
            ) {
              Text(
                text = "Deposit",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
              )
            }

            Button(
              onClick = onDetailsClick,
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = DarkSurfaceBorder,
                contentColor = DarkTextPrimary
              ),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("details_button")
            ) {
              Text(
                text = "Details",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      // Quick Actions Section
      Text(
        text = "QUICK ACTIONS",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        color = DarkTextSecondary,
        modifier = Modifier.padding(horizontal = 8.dp)
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        QuickActionButton("Markets", Icons.Default.TrendingUp) { onQuickActionClick("Markets") }
        QuickActionButton("Swap", Icons.Default.SwapHoriz) { onQuickActionClick("Swap") }
        QuickActionButton("Assets", Icons.Default.GridView) { onQuickActionClick("Assets") }
        QuickActionButton("More", Icons.Default.MoreHoriz) { onQuickActionClick("More") }
      }

      Spacer(modifier = Modifier.height(28.dp))
    }

    // Recent Activity Bottom Section Card
    item {
      Surface(
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        color = DarkSurface,
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 16.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
        ) {
          // Top pill indicator
          Box(
            modifier = Modifier
              .width(48.dp)
              .height(6.dp)
              .clip(CircleShape)
              .background(DarkSurfaceBorder)
              .align(Alignment.CenterHorizontally)
          )

          Spacer(modifier = Modifier.height(20.dp))

          Text(
            text = "Recent Activity",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkTextPrimary
          )

          Spacer(modifier = Modifier.height(16.dp))

          activities.forEach { item ->
            ActivityRowItem(item = item)
            Spacer(modifier = Modifier.height(12.dp))
          }
        }
      }
    }
  }
}

@Composable
fun QuickActionButton(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clickable(onClick = onClick)
      .testTag("action_$label")
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(56.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(DarkSurface)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = DarkPrimary,
        modifier = Modifier.size(24.dp)
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      color = DarkTextPrimary
    )
  }
}

@Composable
fun ActivityRowItem(item: ActivityItem) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(DarkBackground)
    ) {
      Text(
        text = item.symbol,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = item.symbolColor
      )
    }

    Spacer(modifier = Modifier.width(16.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = item.title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        color = DarkTextPrimary
      )
      Text(
        text = item.time,
        fontSize = 12.sp,
        color = DarkTextSecondary
      )
    }

    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = item.amount,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = DarkTextPrimary
      )
      Text(
        text = item.status,
        fontSize = 12.sp,
        color = if (item.isPositive) AccentGreen else DarkTextSecondary
      )
    }
  }
}

@Composable
fun PortfolioScreen(balance: Double) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
  ) {
    Text(
      text = "Portfolio Overview",
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      color = DarkTextPrimary
    )
    Spacer(modifier = Modifier.height(16.dp))
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = DarkSurface),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("Total Valuation", fontSize = 14.sp, color = DarkTextSecondary)
        Text("$${String.format("%,.2f", balance)}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkTextPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(AccentGreen.copy(alpha = 0.2f))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text("24h +$1,240.50", color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(24.dp))
    Text("Assets Breakdown", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = DarkTextPrimary)
    Spacer(modifier = Modifier.height(12.dp))
    
    val assets = listOf("Bitcoin" to "65%", "Ethereum" to "25%", "Solana" to "10%")
    assets.forEach { (name, percent) ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(name, color = DarkTextPrimary, fontWeight = FontWeight.Medium)
          Text(percent, color = DarkPrimary, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun DiscoverScreen() {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
  ) {
    Text(
      text = "Market Discover",
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      color = DarkTextPrimary
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "Top Performers Today",
      fontSize = 16.sp,
      fontWeight = FontWeight.SemiBold,
      color = DarkTextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))
    
    val discoverItems = listOf(
      "Chainlink" to "+18.2%",
      "Avalanche" to "+14.5%",
      "Polygon" to "+9.8%"
    )
    discoverItems.forEach { (name, gain) ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(name, color = DarkTextPrimary, fontWeight = FontWeight.Medium)
          Text(gain, color = AccentGreen, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun SettingsScreen() {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
  ) {
    Text(
      text = "Settings",
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      color = DarkTextPrimary
    )
    Spacer(modifier = Modifier.height(20.dp))
    
    val settingsOptions = listOf("Security & Biometrics", "Payment Methods", "Notification Preferences", "Theme Mode (Elegant Dark Active)")
    settingsOptions.forEach { option ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(option, color = DarkTextPrimary, fontSize = 15.sp)
          Text("›", color = DarkTextSecondary, fontSize = 20.sp)
        }
      }
    }
  }
}

@Composable
fun DepositDialog(
  onDismiss: () -> Unit,
  onDeposit: (Double) -> Unit
) {
  var amountText by remember { mutableStateOf("500.00") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DarkSurface,
    title = {
      Text("Deposit Funds", color = DarkTextPrimary, fontWeight = FontWeight.Bold)
    },
    text = {
      Column {
        Text("Enter the amount you wish to add to your portfolio:", color = DarkTextSecondary, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Amount ($)") },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DarkPrimary,
            unfocusedBorderColor = DarkSurfaceBorder,
            focusedTextColor = DarkTextPrimary,
            unfocusedTextColor = DarkTextPrimary,
            focusedLabelColor = DarkPrimary,
            unfocusedLabelColor = DarkTextSecondary
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("deposit_input")
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val amt = amountText.toDoubleOrNull() ?: 0.0
          if (amt > 0) {
            onDeposit(amt)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary, contentColor = DarkOnSecondaryContainer),
        modifier = Modifier.testTag("confirm_deposit_button")
      ) {
        Text("Confirm")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = DarkTextSecondary)
      }
    }
  )
}

@Composable
fun DetailsDialog(
  balance: Double,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DarkSurface,
    title = {
      Text("Portfolio Details", color = DarkTextPrimary, fontWeight = FontWeight.Bold)
    },
    text = {
      Column {
        Text("Total Portfolio Value: $${String.format("%,.2f", balance)}", color = DarkTextPrimary, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Unrealized Profit: +$2,740.10 (+12.4%)", color = AccentGreen, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("24h Volume: $4,120.00", color = DarkTextSecondary, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Risk Level: Moderate / Diversified", color = DarkTextSecondary, fontSize = 14.sp)
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary, contentColor = DarkOnSecondaryContainer)
      ) {
        Text("Close")
      }
    }
  )
}

@Composable
fun ElegantBottomNav(
  selectedTab: String,
  onTabSelected: (String) -> Unit
) {
  Surface(
    color = DarkSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(0.dp))
      .navigationBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(72.dp)
        .padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically
    ) {
      NavTabItem("Home", "home", Icons.Default.Home, selectedTab == "home") { onTabSelected("home") }
      NavTabItem("Portfolio", "portfolio", Icons.Default.PieChart, selectedTab == "portfolio") { onTabSelected("portfolio") }
      NavTabItem("Discover", "discover", Icons.Default.Explore, selectedTab == "discover") { onTabSelected("discover") }
      NavTabItem("Settings", "settings", Icons.Default.Settings, selectedTab == "settings") { onTabSelected("settings") }
    }
  }
}

@Composable
fun NavTabItem(
  label: String,
  tabKey: String,
  icon: ImageVector,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = Modifier
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp)
      .testTag("nav_tab_$tabKey")
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .width(56.dp)
        .height(32.dp)
        .clip(CircleShape)
        .background(if (isSelected) DarkSecondaryContainer else Color.Transparent)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (isSelected) DarkOnSecondaryContainer else DarkTextSecondary,
        modifier = Modifier.size(20.dp)
      )
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
      color = if (isSelected) DarkTextPrimary else DarkTextSecondary
    )
  }
}

