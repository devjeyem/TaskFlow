package com.example.taskflow

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.taskflow.ui.theme.TaskFlowTheme
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// Vibrant Gradient Color Palette
object AppColors {
    // Ocean gradient
    val OceanStart = Color(0xFF667EEA)
    val OceanEnd = Color(0xFF64B5F6)

    // Accent colors
    val Accent1 = Color(0xFF667EEA)
    val Accent2 = Color(0xFFf093fb)

    // Background
    val Background = Color(0xFFF0F4FF)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF5F7FF)

    // Priority colors - More vibrant
    val PriorityHigh = Color(0xFFFF6B6B)
    val PriorityHighLight = Color(0xFFFFE0E0)
    val PriorityMed = Color(0xFFFFB347)
    val PriorityMedLight = Color(0xFFFFF0DB)
    val PriorityLow = Color(0xFF4ECDC4)
    val PriorityLowLight = Color(0xFFE0FAF8)

    // Text colors
    val OnSurface = Color(0xFF2D3748)
    val OnSurfaceVariant = Color(0xFF718096)

    // Error
    val Error = Color(0xFFFF6B6B)

    // Main gradient brush
    val headerGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF667EEA),
            Color(0xFF764BA2),
            Color(0xFFf093fb)
        )
    )

    val fabGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFFf093fb),
            Color(0xFF667EEA)
        )
    )
}

enum class Priority(val displayName: String) {
    LOW("Low"),
    MEDIUM("Med"),
    HIGH("High")
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val dueDate: Long? = null,
    val dueTime: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val imageUri: String? = null  // Camera API: Stores URI of attached photo
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskFlowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppColors.Background
                ) {
                    TaskFlowApp()
                }
            }
        }
    }
}

/**
 * Main App composable - simplified without separate camera screen
 * Camera is now integrated directly into task creation
 */
@Composable
fun TaskFlowApp() {
    // Get ViewModel instance - connects to database
    val viewModel: TaskViewModel = viewModel()
    
    // Splash screen state
    var showSplash by remember { mutableStateOf(true) }
    
    // Auto-hide splash after delay
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1800) // 1.8 seconds
        showSplash = false
    }
    
    if (showSplash) {
        SplashScreen()
    } else {
        TodoListScreen(viewModel = viewModel)
    }
}

/**
 * Splash Screen with app name and catchy tagline
 */
@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.headerGradient),
        contentAlignment = Alignment.Center
    ) {
        // Decorative circles (same as header)
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopStart)
                .offset(x = (-50).dp, y = (-50).dp)
                .background(Color.White.copy(alpha = 0.1f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 50.dp, y = 50.dp)
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
        )
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(20.dp, CircleShape)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = AppColors.Accent1
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // App Name
            Text(
                text = "TaskFlow",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = Offset(2f, 4f),
                        blurRadius = 8f
                    )
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Catchy Tagline
            Text(
                text = "Get Things Done, Effortlessly ✨",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    // Collect tasks from database - automatically updates when data changes
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    var filterOption by remember { mutableStateOf("All") }
    
    // State for photo viewer dialog
    var photoToView by remember { mutableStateOf<String?>(null) }

    val filteredTasks = when (filterOption) {
        "Active" -> tasks.filter { !it.isCompleted }
        "Completed" -> tasks.filter { it.isCompleted }
        else -> tasks
    }

    val sortedTasks = filteredTasks.sortedWith(
        compareBy<Task> { it.isCompleted }
            .thenBy { it.dueDate ?: Long.MAX_VALUE }
            .thenByDescending { it.priority }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.headerGradient)
                    .statusBarsPadding()
            ) {
                // Decorative circles
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .offset(x = (-30).dp, y = (-30).dp)
                        .background(
                            Color.White.copy(alpha = 0.1f),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = 20.dp)
                        .background(
                            Color.White.copy(alpha = 0.08f),
                            CircleShape
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TaskFlow",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.2f),
                                        offset = Offset(2f, 2f),
                                        blurRadius = 4f
                                    )
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = getFormattedDate(),
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stats card with glassmorphism effect
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.1f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${tasks.count { it.isCompleted }}/${tasks.size}",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Completed",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Filter chips with better styling
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("All", "Active", "Completed").forEach { filter ->
                            val isSelected = filterOption == filter
                            Surface(
                                onClick = { filterOption = filter },
                                shape = RoundedCornerShape(25.dp),
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.shadow(
                                    elevation = if (isSelected) 4.dp else 0.dp,
                                    shape = RoundedCornerShape(25.dp)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (filter) {
                                            "All" -> Icons.AutoMirrored.Filled.List
                                            "Active" -> Icons.Default.PlayArrow
                                            else -> Icons.Default.CheckCircle
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) AppColors.Accent1 else Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = filter,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) AppColors.Accent1 else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (sortedTasks.isEmpty()) {
                EmptyState(
                    filterOption = filterOption,
                    onAddClick = { showAddDialog = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedTasks, key = { it.id }) { task ->
                        EnhancedTaskCard(
                            task = task,
                            onCheckedChange = { checked ->
                                // Update task in database
                                viewModel.updateTask(task.copy(isCompleted = checked))
                            },
                            onDeleteClick = {
                                taskToDelete = task
                                showDeleteDialog = true
                            },
                            onViewPhoto = { imageUri ->
                                photoToView = imageUri
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
        }

        // Gradient FAB
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(60.dp)
                .shadow(12.dp, CircleShape)
                .background(AppColors.fabGradient, CircleShape)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Task",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onTaskAdded = { newTask ->
                // Save to database
                viewModel.addTask(newTask)
                showAddDialog = false
            }
        )
    }

    if (showDeleteDialog && taskToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            AppColors.PriorityHighLight,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = AppColors.Error,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    "Delete Task?",
                    color = AppColors.OnSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${taskToDelete?.title}\"?",
                    color = AppColors.OnSurfaceVariant
                )
            },
            containerColor = AppColors.Surface,
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                Button(
                    onClick = {
                        // Delete from database
                        taskToDelete?.let { viewModel.deleteTask(it) }
                        showDeleteDialog = false
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Error
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        "Cancel",
                        color = AppColors.OnSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
    
    // Photo viewer dialog
    if (photoToView != null) {
        PhotoViewerDialog(
            imageUri = photoToView!!,
            onDismiss = { photoToView = null }
        )
    }
}

@Composable
fun EnhancedTaskCard(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDeleteClick: () -> Unit,
    onViewPhoto: (String) -> Unit = {}
) {
    val priorityColor = when (task.priority) {
        Priority.HIGH -> AppColors.PriorityHigh
        Priority.MEDIUM -> AppColors.PriorityMed
        Priority.LOW -> AppColors.PriorityLow
    }

    val priorityLightColor = when (task.priority) {
        Priority.HIGH -> AppColors.PriorityHighLight
        Priority.MEDIUM -> AppColors.PriorityMedLight
        Priority.LOW -> AppColors.PriorityLowLight
    }

    val isOverdue = task.dueDate?.let { it < System.currentTimeMillis() && !task.isCompleted } ?: false

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (task.isCompleted) 2.dp else 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = priorityColor.copy(alpha = 0.15f),
                spotColor = priorityColor.copy(alpha = 0.2f)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted)
                Color(0xFFF8F8FC)
            else
                Color.White
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (task.isCompleted)
                Color(0xFFE2E8F0)
            else
                priorityColor.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Priority indicator with gradient
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(70.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                priorityColor,
                                priorityColor.copy(alpha = 0.5f)
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Custom checkbox
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (task.isCompleted)
                            Brush.linearGradient(listOf(AppColors.Accent1, AppColors.Accent2))
                        else
                            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .then(
                        if (!task.isCompleted)
                            Modifier.background(Color.Transparent, CircleShape)
                        else
                            Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color.Transparent,
                        uncheckedColor = AppColors.OnSurfaceVariant,
                        checkmarkColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.isCompleted)
                        TextDecoration.LineThrough
                    else
                        null,
                    color = if (task.isCompleted)
                        AppColors.OnSurfaceVariant
                    else
                        AppColors.OnSurface
                )

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        fontSize = 14.sp,
                        color = AppColors.OnSurfaceVariant,
                        textDecoration = if (task.isCompleted)
                            TextDecoration.LineThrough
                        else
                            null,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // First row: Date, Time, Priority badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (task.dueDate != null) {
                        Surface(
                            color = if (isOverdue)
                                AppColors.PriorityHighLight
                            else
                                AppColors.OceanEnd.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = if (isOverdue) AppColors.PriorityHigh else AppColors.OceanStart
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = formatDate(task.dueDate),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isOverdue) AppColors.PriorityHigh else AppColors.OceanStart
                                )
                            }
                        }
                    }

                    if (task.dueTime != null) {
                        Surface(
                            color = AppColors.Accent2.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = AppColors.Accent2
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = task.dueTime,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AppColors.Accent2
                                )
                            }
                        }
                    }

                    Surface(
                        color = priorityLightColor,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = task.priority.displayName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = priorityColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }
                
                // Camera API: "View Photo" button below badges
                if (task.imageUri != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        onClick = { onViewPhoto(task.imageUri) },
                        color = AppColors.Accent1.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBox,
                                contentDescription = "View photo",
                                modifier = Modifier.size(14.dp),
                                tint = AppColors.Accent1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "View Photo",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppColors.Accent1
                            )
                        }
                    }
                }
            }

            // Delete button with subtle background
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AppColors.PriorityHighLight.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Task",
                        tint = AppColors.Error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onTaskAdded: (Task) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var selectedTime by remember { mutableStateOf<String?>(null) }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
    
    // Camera API: State for captured image
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    
    // Camera API: Check if camera permission is granted
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    // Camera API: Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (!isGranted) {
            showPermissionDeniedDialog = true
        }
    }
    
    // Camera API: Camera launcher using TakePicture contract
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri = tempImageUri
            Toast.makeText(context, "Photo attached!", Toast.LENGTH_SHORT).show()
        }
    }
    
    // Camera API: Function to create image file URI using FileProvider
    fun createImageUri(): Uri? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val imageFileName = "TASK_${timeStamp}.jpg"
            val imagesDir = File(context.cacheDir, "images")
            if (!imagesDir.exists()) imagesDir.mkdirs()
            val imageFile = File(imagesDir, imageFileName)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }
    
    // Camera API: Function to launch camera with permission check
    fun launchCamera() {
        if (hasPermission) {
            val uri = createImageUri()
            if (uri != null) {
                tempImageUri = uri
                cameraLauncher.launch(uri)
            }
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = AppColors.Surface,
            modifier = Modifier.shadow(16.dp, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header with gradient accent
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(AppColors.headerGradient, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "New Task",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.OnSurface
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title *") },
                    placeholder = { Text("e.g., Buy groceries") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = AppColors.Accent1
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Accent1,
                        unfocusedBorderColor = AppColors.OnSurfaceVariant.copy(alpha = 0.5f),
                        focusedLabelColor = AppColors.Accent1,
                        unfocusedLabelColor = AppColors.OnSurfaceVariant,
                        focusedTextColor = AppColors.OnSurface,
                        unfocusedTextColor = AppColors.OnSurface,
                        focusedPlaceholderColor = AppColors.OnSurfaceVariant,
                        unfocusedPlaceholderColor = AppColors.OnSurfaceVariant,
                        cursorColor = AppColors.Accent1
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    placeholder = { Text("Add details...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Accent1,
                        unfocusedBorderColor = AppColors.OnSurfaceVariant.copy(alpha = 0.5f),
                        focusedLabelColor = AppColors.Accent1,
                        unfocusedLabelColor = AppColors.OnSurfaceVariant,
                        focusedTextColor = AppColors.OnSurface,
                        unfocusedTextColor = AppColors.OnSurface,
                        focusedPlaceholderColor = AppColors.OnSurfaceVariant,
                        unfocusedPlaceholderColor = AppColors.OnSurfaceVariant,
                        cursorColor = AppColors.Accent1
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    calendar.set(year, month, day)
                                    selectedDate = calendar.timeInMillis
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (selectedDate != null) AppColors.Accent1 else AppColors.OnSurfaceVariant
                        )
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedDate != null)
                                formatDate(selectedDate!!)
                            else
                                "Date",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    selectedTime = String.format("%02d:%02d", hour, minute)
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                false
                            ).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (selectedTime != null) AppColors.Accent2 else AppColors.OnSurfaceVariant
                        )
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedTime ?: "Time",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                // Camera API: Camera button to attach photo
                OutlinedButton(
                    onClick = { launchCamera() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (capturedImageUri != null) AppColors.PriorityLow else AppColors.OnSurfaceVariant
                    )
                ) {
                    Icon(
                        Icons.Default.AccountBox,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (capturedImageUri != null) "Photo Attached ✓" else "Attach Photo (Camera)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Camera API: Display captured image preview
                if (capturedImageUri != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(capturedImageUri),
                            contentDescription = "Captured photo preview",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        // Remove photo button
                        IconButton(
                            onClick = { capturedImageUri = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(28.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove photo",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Priority",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.OnSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Priority.entries.forEach { priority ->
                        val color = when (priority) {
                            Priority.HIGH -> AppColors.PriorityHigh
                            Priority.MEDIUM -> AppColors.PriorityMed
                            Priority.LOW -> AppColors.PriorityLow
                        }
                        val lightColor = when (priority) {
                            Priority.HIGH -> AppColors.PriorityHighLight
                            Priority.MEDIUM -> AppColors.PriorityMedLight
                            Priority.LOW -> AppColors.PriorityLowLight
                        }

                        val isSelected = selectedPriority == priority

                        Surface(
                            onClick = { selectedPriority = priority },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) lightColor else AppColors.SurfaceVariant,
                            border = if (isSelected) BorderStroke(2.dp, color) else null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = priority.displayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) color else AppColors.OnSurfaceVariant,
                                modifier = Modifier
                                    .padding(vertical = 12.dp)
                                    .fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            "Cancel",
                            color = AppColors.OnSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val newTask = Task(
                                    title = title,
                                    description = description,
                                    dueDate = selectedDate,
                                    dueTime = selectedTime,
                                    priority = selectedPriority,
                                    imageUri = capturedImageUri?.toString()  // Camera API: Save image URI
                                )
                                onTaskAdded(newTask)
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Accent1
                        )
                    ) {
                        Text(
                            "Add Task",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
    
    // Camera API: Permission denied dialog
    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(AppColors.PriorityHighLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = AppColors.Error,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    "Camera Permission Required",
                    fontWeight = FontWeight.Bold,
                    color = AppColors.OnSurface
                )
            },
            text = {
                Text(
                    "Camera permission is needed to attach photos to tasks. Please grant permission to use this feature.",
                    color = AppColors.OnSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermissionDeniedDialog = false
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Accent1),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Try Again", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDeniedDialog = false }) {
                    Text("Cancel", color = AppColors.OnSurfaceVariant)
                }
            },
            containerColor = AppColors.Surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun EmptyState(filterOption: String, onAddClick: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Gradient circle background - clickable to add task
        Box(
            modifier = Modifier
                .size(120.dp)
                .shadow(16.dp, CircleShape)
                .clip(CircleShape)
                .background(AppColors.headerGradient, CircleShape)
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (filterOption) {
                    "Completed" -> Icons.Default.CheckCircle
                    "Active" -> Icons.Default.Star
                    else -> Icons.Default.Add
                },
                contentDescription = "Add new task",
                modifier = Modifier.size(56.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = when (filterOption) {
                "Completed" -> "No completed tasks yet"
                "Active" -> "All caught up!"
                else -> "No tasks yet"
            },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.OnSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = when (filterOption) {
                "Completed" -> "Complete some tasks to see them here"
                "Active" -> "Add new tasks to get started"
                else -> "Tap the + button to add your first task"
            },
            fontSize = 15.sp,
            color = AppColors.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Dialog to view a photo in full screen
 */
@Composable
fun PhotoViewerDialog(
    imageUri: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black)
        ) {
            // Full image
            Image(
                painter = rememberAsyncImagePainter(Uri.parse(imageUri)),
                contentDescription = "Task photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Fit
            )
            
            // Close button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(36.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

fun getFormattedDate(): String {
    val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
    return sdf.format(Date())
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
fun TaskFlowPreview() {
    TaskFlowTheme {
        TaskFlowApp()
    }
}