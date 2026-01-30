package com.demo.app.data.sample

/**
 * Sample Base64-encoded image strings for testing JPG, PNG, JPEG, and SVG formats.
 */
object SampleBase64 {
    // Large PNG sample: paste full base64 below (data URL prefix optional; newlines/whitespace are stripped)
    // PNG sample is loaded from res/raw/sample_png_base64.txt at runtime (avoids "UTF8 string too large").
    enum class Type { PNG, JPG, JPEG, SVG }

    fun getBase64ForType(context: android.content.Context, type: Type): String {
        return when (type) {
            Type.PNG -> context.resources.openRawResource(com.demo.app.R.raw.sample_png_base64)
                .use { it.bufferedReader().readText() }.trim().replace(Regex("\\s"), "")
            Type.JPG -> context.resources.openRawResource(com.demo.app.R.raw.sample_jpg_base64)
                .use { it.bufferedReader().readText() }.trim().replace(Regex("\\s"), "")
            Type.JPEG -> context.resources.openRawResource(com.demo.app.R.raw.sample_jpeg_base64)
                .use { it.bufferedReader().readText() }.trim().replace(Regex("\\s"), "")
            Type.SVG -> SVG
        }
    }


    const val SVG = "PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0idXRmLTgiPz48IS0tIFVwbG9hZGVkIHRvOiBTVkcgUmVwbywgd3d3LnN2Z3JlcG8uY29tLCBHZW5lcmF0b3I6IFNWRyBSZXBvIE1peGVyIFRvb2xzIC0tPgo8c3ZnIHdpZHRoPSI4MDBweCIgaGVpZ2h0PSI4MDBweCIgdmlld0JveD0iMCAtMTEgNzAgNzAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+DQo8cmVjdCB4PSIwLjUiIHk9IjAuNSIgd2lkdGg9IjY5IiBoZWlnaHQ9IjQ3IiByeD0iNS41IiBmaWxsPSJ3aGl0ZSIgc3Ryb2tlPSIjRDlEOUQ5Ii8+DQo8cGF0aCBmaWxsLXJ1bGU9ImV2ZW5vZGQiIGNsaXAtcnVsZT0iZXZlbm9kZCIgZD0iTTM1LjM5NDUgMzQuNzYxOUMzMy4wMTE0IDM2LjgxODQgMjkuOTIgMzguMDU5OSAyNi41NDIxIDM4LjA1OTlDMTkuMDA0NyAzOC4wNTk5IDEyLjg5NDUgMzEuODc4OCAxMi44OTQ1IDI0LjI1NEMxMi44OTQ1IDE2LjYyOTEgMTkuMDA0NyAxMC40NDggMjYuNTQyMSAxMC40NDhDMjkuOTIgMTAuNDQ4IDMzLjAxMTQgMTEuNjg5NSAzNS4zOTQ1IDEzLjc0NjFDMzcuNzc3NyAxMS42ODk1IDQwLjg2OSAxMC40NDggNDQuMjQ3IDEwLjQ0OEM1MS43ODQzIDEwLjQ0OCA1Ny44OTQ1IDE2LjYyOTEgNTcuODk0NSAyNC4yNTRDNTcuODk0NSAzMS44Nzg4IDUxLjc4NDMgMzguMDU5OSA0NC4yNDcgMzguMDU5OUM0MC44NjkgMzguMDU5OSAzNy43Nzc3IDM2LjgxODQgMzUuMzk0NSAzNC43NjE5WiIgZmlsbD0iI0VEMDAwNiIvPg0KPHBhdGggZmlsbC1ydWxlPSJldmVub2RkIiBjbGlwLXJ1bGU9ImV2ZW5vZGQiIGQ9Ik0zNS4zOTQ1IDM0Ljc2MTlDMzguMzI4OSAzMi4yMjk2IDQwLjE4OTYgMjguNDYxNiA0MC4xODk2IDI0LjI1NEM0MC4xODk2IDIwLjA0NjMgMzguMzI4OSAxNi4yNzgzIDM1LjM5NDUgMTMuNzQ2MUMzNy43Nzc3IDExLjY4OTUgNDAuODY5IDEwLjQ0OCA0NC4yNDcgMTAuNDQ4QzUxLjc4NDMgMTAuNDQ4IDU3Ljg5NDUgMTYuNjI5MSA1Ny44OTQ1IDI0LjI1NEM1Ny44OTQ1IDMxLjg3ODggNTEuNzg0MyAzOC4wNTk5IDQ0LjI0NyAzOC4wNTk5QzQwLjg2OSAzOC4wNTk5IDM3Ljc3NzcgMzYuODE4NCAzNS4zOTQ1IDM0Ljc2MTlaIiBmaWxsPSIjRjlBMDAwIi8+DQo8cGF0aCBmaWxsLXJ1bGU9ImV2ZW5vZGQiIGNsaXAtcnVsZT0iZXZlbm9kZCIgZD0iTTM1LjM5NDYgMTMuNzQ2MUMzOC4zMjkgMTYuMjc4NCA0MC4xODk3IDIwLjA0NjMgNDAuMTg5NyAyNC4yNTRDNDAuMTg5NyAyOC40NjE2IDM4LjMyOSAzMi4yMjk1IDM1LjM5NDYgMzQuNzYxOEMzMi40NjAzIDMyLjIyOTUgMzAuNTk5NiAyOC40NjE2IDMwLjU5OTYgMjQuMjU0QzMwLjU5OTYgMjAuMDQ2MyAzMi40NjAzIDE2LjI3ODQgMzUuMzk0NiAxMy43NDYxWiIgZmlsbD0iI0ZGNUUwMCIvPg0KPC9zdmc+"
}
