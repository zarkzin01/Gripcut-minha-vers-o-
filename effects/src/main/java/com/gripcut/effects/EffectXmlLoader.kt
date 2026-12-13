package com.gripcut.effects

import android.content.Context
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

/** Loads GripCut's documented, deliberately small effect XML contract. */
object EffectXmlLoader {
    fun load(context: Context, assetPath: String): EffectDefinition =
        context.assets.open(assetPath).use(::parse)

    fun parse(input: InputStream): EffectDefinition {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(input, "UTF-8")
        }
        var id = ""; var name = "Efeito"; var description = ""; var category = "custom"
        val params = mutableListOf<EffectParameter>()
        var shader = ""
        var inShader = false
        val shaderText = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "effect" -> {
                        id = parser.getAttributeValue(null, "id") ?: ""
                        name = parser.getAttributeValue(null, "name") ?: name
                        description = parser.getAttributeValue(null, "desc") ?: ""
                        category = parser.getAttributeValue(null, "category") ?: category
                    }
                    "shader" -> inShader = true
                    "slider", "switch", "color", "point", "selector", "xyz" -> {
                        val kind = parser.name
                        val pid = parser.getAttributeValue(null, "id") ?: ""
                        if (pid.isNotBlank()) {
                            val default = when (kind) {
                                "point" -> "${parser.getAttributeValue(null, "defaultX") ?: "0.5"},${parser.getAttributeValue(null, "defaultY") ?: "0.5"}"
                                "xyz" -> listOf("X", "Y", "Z").joinToString(",") { parser.getAttributeValue(null, "default$it") ?: "0" }
                                else -> parser.getAttributeValue(null, "default") ?: if (kind == "switch") "false" else "0"
                            }
                            val opts = parser.getAttributeValue(null, "options")?.split('|') ?: emptyList()
                            params += EffectParameter(pid, kind,
                                parser.getAttributeValue(null, "label") ?: pid,
                                default,
                                parser.getAttributeValue(null, "min")?.toFloatOrNull(),
                                parser.getAttributeValue(null, "max")?.toFloatOrNull(),
                                parser.getAttributeValue(null, "step")?.toFloatOrNull(),
                                opts,
                                parser.getAttributeValue(null, "group"))
                        }
                    }
                }
                XmlPullParser.TEXT -> if (inShader) shaderText.append(parser.text)
                XmlPullParser.END_TAG -> if (parser.name == "shader") inShader = false
            }
            event = parser.next()
        }
        shader = shaderText.toString().trim()
        require(id.isNotBlank()) { "Effect XML is missing effect id" }
        require(shader.isNotBlank()) { "Effect $id is missing its fragment shader" }
        require(params.any { it.id == "inputImg" } || shader.contains("texture(")) {
            "Effect $id does not appear to sample an input texture"
        }
        return EffectDefinition(id, name, description, category, params, shader)
    }
}
