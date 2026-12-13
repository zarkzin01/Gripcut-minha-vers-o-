package com.gripcut.effects

import android.opengl.GLES30

/** Compiles a fragment shader; the video compositor must still bind textures/uniforms and draw. */
object EffectShaderCompiler {
    private const val VERTEX = """
        #version 300 es
        precision highp float;
        in vec2 aPosition;
        in vec2 aTexCoord;
        out vec2 acScreenNorm;
        void main() { acScreenNorm = aTexCoord; gl_Position = vec4(aPosition, 0.0, 1.0); }
    """

    fun compile(definition: EffectDefinition): Int {
        val fragment = buildFragmentSource(definition)
        val vertexId = compileShader(GLES30.GL_VERTEX_SHADER, VERTEX)
        val fragmentId = compileShader(GLES30.GL_FRAGMENT_SHADER, fragment)
        val program = GLES30.glCreateProgram()
        check(program != 0) { "OpenGL could not create a shader program" }
        GLES30.glAttachShader(program, vertexId)
        GLES30.glAttachShader(program, fragmentId)
        GLES30.glLinkProgram(program)
        val status = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(program)
            GLES30.glDeleteProgram(program)
            GLES30.glDeleteShader(vertexId); GLES30.glDeleteShader(fragmentId)
            error("Effect link failed (${definition.id}): $log")
        }
        GLES30.glDeleteShader(vertexId); GLES30.glDeleteShader(fragmentId)
        return program
    }

    fun buildFragmentSource(definition: EffectDefinition): String {
        val uniforms = definition.parameters.mapNotNull { p ->
            when (p.kind) {
                "texture" -> "uniform sampler2D ${p.id};"
                "slider" -> "uniform float ${p.id};"
                "switch" -> "uniform bool ${p.id};"
                "color" -> "uniform vec4 ${p.id};"
                "point" -> "uniform vec2 ${p.id};"
                "selector" -> "uniform int ${p.id};"
                "xyz" -> "uniform vec3 ${p.id};"
                else -> null
            }
        }.joinToString("\n")
        return """
            #version 300 es
            precision highp float;
            in vec2 acScreenNorm;
            out vec4 fragColor;
            uniform float acTime;
            uniform float acProgress;
            uniform vec2 acResolution;
            uniform vec2 acTexelSize;
            uniform float acAspect;
            $uniforms
            ${definition.fragmentShader}
        """.trimIndent()
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        check(shader != 0) { "OpenGL could not create shader" }
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            GLES30.glDeleteShader(shader)
            error("GLSL compile failed: $log")
        }
        return shader
    }
}
