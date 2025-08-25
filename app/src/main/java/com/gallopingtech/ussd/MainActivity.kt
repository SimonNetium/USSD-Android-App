package com.gallopingtech.ussd

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import android.Manifest
import android.annotation.SuppressLint

import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private val REQUEST_CALL_PERMISSION = 100

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.startUSSD).setOnClickListener(){
            val intent = Intent(this, USSDRequestService::class.java)
            startService(intent)
        }
        findViewById<Button>(R.id.stopUSSD).setOnClickListener(){
            val intent = Intent(this, USSDRequestService::class.java)
            stopService(intent)
        }

//        findViewById<Button>(R.id.startUSSD).setOnClickListener {
//            USSDService.resetFlow()
//            if (ActivityCompat.checkSelfPermission(
//                    this,
//                    Manifest.permission.CALL_PHONE
//                ) != PackageManager.PERMISSION_GRANTED
//            ) {
//                ActivityCompat.requestPermissions(
//                    this,
//                    arrayOf(Manifest.permission.CALL_PHONE),
//                    REQUEST_CALL_PERMISSION
//                )
//            } else {
//                callUSSD("*140#")
//            }
//        }

//        findViewById<Button>(R.id.startUSSD).setOnClickListener(){
//            val ussdCode = loadUssdCodeFromJson()
//
//            if (ussdCode != null) {
//                startUssd(ussdCode)
//            }
//        }


    }

    private fun loadUssdCodeFromJson(): String? {
        return try {
            val jsonString = applicationContext.assets
                .open("ussd_flow.json")
                .bufferedReader().use { it.readText() }

            val json = JSONObject(jsonString)
            json.getString("code")
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    private fun startUssd(code: String) {
        // encode * and # properly for tel: URI
        val ussd = code.replace("#", Uri.encode("#"))
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$ussd"))

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), 1)
            return
        }

        startActivity(intent)
    }
        private fun callUSSD(code: String) {
            val uri = Uri.parse("tel:" + code.replace("#", Uri.encode("#")))
            val intent = Intent(Intent.ACTION_CALL, uri)
            startActivity(intent)

        }

    }