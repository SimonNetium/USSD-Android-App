package com.gallopingtech.ussd


import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONObject

class USSDService : AccessibilityService() {

    private var currentStep = 0
    private var steps: List<String> = emptyList()

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        steps = loadStepsFromJson()
    }

    private fun loadStepsFromJson(): List<String> {
        return try {
            val jsonString = applicationContext.assets
                .open("ussd_flow.json")
                .bufferedReader().use { it.readText() }

            val json = JSONObject(jsonString)
            val stepsArray = json.getJSONArray("steps")

            val result = mutableListOf<String>()
            for (i in 0 until stepsArray.length()) {
                result.add(stepsArray.getJSONObject(i).getString("reply"))
            }
            result
        } catch (e: Exception) {
            Log.e("USSD", "Failed to load JSON steps", e)
            emptyList()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val rootNode = rootInActiveWindow ?: return
        val text = getUSSDText(rootNode)

        if (text.isNotEmpty()) {
            Log.d("USSD", "Screen[$currentStep]: $text")

            // Decide action based on step
            if (currentStep < steps.size) {
                val reply = steps[currentStep]
                if (reply.isNotEmpty()) {
                    enterTextAndSend(rootNode, reply)
                } else {
                    clickButton(rootNode, "OK")
                }
                currentStep++
            } else {
                // End of flow
                Log.d("USSD", "Final USSD message: $text")
            }
        }
    }

    override fun onInterrupt() {
        Log.d("USSD", "Service Interrupted")
    }

    private fun getUSSDText(node: AccessibilityNodeInfo): String {
        val sb = StringBuilder()
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                child.text?.let { sb.append(it).append("\n") }
                sb.append(getUSSDText(child))
            }
        }
        return sb.toString().trim()
    }

    private fun clickButton(node: AccessibilityNodeInfo, text: String) {
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                if (child.text != null && child.text.toString().equals(text, ignoreCase = true)) {
                    child.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return
                }
                clickButton(child, text)
            }
        }
    }

    private fun enterTextAndSend(node: AccessibilityNodeInfo, input: String) {
        val editText = findInputField(node)
        editText?.apply {
            performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            val args = android.os.Bundle()
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, input)
            performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        }
        clickButton(node, "Send")
        clickButton(node, "OK")
    }

    private fun findInputField(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                if (child.className != null && child.className.toString().contains("EditText")) {
                    return child
                }
                val result = findInputField(child)
                if (result != null) return result
            }
        }
        return null
    }
    companion object {
        private var instance: USSDService? = null

        fun resetFlow() {
            instance?.currentStep = 0
        }
    }

//    override fun onServiceConnected() {
//        super.onServiceConnected()
//        instance = this
//    }

}
