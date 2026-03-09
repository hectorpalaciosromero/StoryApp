package com.storya.storyapp

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView

class CustomProgressDialog(context: Context) {
    private val dialog: AlertDialog
    private val titleView: TextView
    private val messageView: TextView

    init {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_progress, null)
        titleView = view.findViewById(R.id.dialog_title)
        messageView = view.findViewById(R.id.dialog_message)

        dialog = AlertDialog.Builder(context)
            .setView(view)
            .setCancelable(false)
            .create()
    }

    fun setTitle(title: String) {
        titleView.text = title
        titleView.visibility = View.VISIBLE
    }

    fun setMessage(message: String) {
        messageView.text = message
        messageView.visibility = View.VISIBLE
    }

    fun setCanceledOnTouchOutside(cancel: Boolean) {
        dialog.setCanceledOnTouchOutside(cancel)
    }

    fun show() {
        dialog.show()
    }

    fun dismiss() {
        if (dialog.isShowing) {
            dialog.dismiss()
        }
    }
}
