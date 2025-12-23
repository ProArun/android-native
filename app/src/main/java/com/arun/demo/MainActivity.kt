package com.arun.demo

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import com.arun.demo.ui.theme.DemoTheme

class MainActivity : ComponentActivity(), OnSumCalculatedListener {
    companion object {
        init {
            System.loadLibrary("native-lib")
        }
    }

    private external fun getApiKey(id: Int): String
    private external fun sumFromJni(a: Int, b:Int): Int

    private external fun convertToGrayscale(pixels: IntArray, width: Int, height: Int): IntArray

    fun loadImageFromAssets(fileName: String): Bitmap? {
        return try {
            this.assets.open(fileName).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun bitmapToIntArray(bitmap: Bitmap): IntArray {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        return pixels
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DemoTheme {
                var originalBitmap = remember { mutableStateOf<Bitmap?>(null) }
                var grayscaleBitmap = remember { mutableStateOf<Bitmap?>(null) }
                LaunchedEffect(Unit) {
                    val appSecret1 = getApiKey(1)
                    Log.d("TAG", "onCreate:1 $appSecret1")
                    val appSecret2 = getApiKey(2)
                    Log.d("TAG", "onCreate:2 $appSecret2")
                    val appSecret3 = getApiKey(3)
                    Log.d("TAG", "onCreate:3 $appSecret3")
                    val sum1 = sumFromJni(2,3)
                    Log.d("TAG", "onCreate: sum $sum1 ")

                    val bitmap = loadImageFromAssets("image.png")
                    originalBitmap.value = bitmap
                    bitmap?.let {
                        val pixels = bitmapToIntArray(it)
                        val width = it.width
                        val height = it.height
                        val grayscalePixels = convertToGrayscale(pixels, width, height)
                         grayscaleBitmap.value = Bitmap.createBitmap(grayscalePixels,width, height, Bitmap.Config.ARGB_8888)
                    }
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())){
                        Greeting(
                            name = "Android"
                        )
                        originalBitmap.value?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Original Image",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        grayscaleBitmap.value?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "GrayScale Image",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onSumCalculated(result: Int) {
        runOnUiThread {
            Log.d("TAG", "onSumCalculated: $result")
            Toast.makeText(this@MainActivity, "result $result", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DemoTheme {
        Greeting("Android")
    }
}
