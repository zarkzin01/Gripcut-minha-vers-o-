# GripCut — integração de efeitos GPU

Este módulo foi adicionado ao repositório como uma biblioteca Android independente. Ele contém modelos de efeitos, leitor XML limitado, compilador GLSL ES 3.00 e dois efeitos de exemplo próprios.

## Ativar no projeto principal

1. Adicione `include(":effects")` ao `settings.gradle.kts` da aplicação.
2. No `build.gradle.kts` do módulo `app`, adicione `implementation(project(":effects"))`.
3. Carregue um efeito com `EffectXmlLoader.load(context, "effects/brightness-contrast.xml")`.
4. Compile no contexto EGL/OpenGL ES 3.0 da thread de renderização usando `EffectShaderCompiler.compile(definition)`.

O compositor ainda precisa vincular as texturas e uniforms, desenhar o quad, gerir FBOs e conectar o resultado à timeline e exportação. Portanto, este commit adiciona a base do motor de efeitos; não afirma que o editor completo já esteja renderizando esses efeitos.

A integração final no aplicativo requer o projeto-fonte Android do GripCut. O ZIP atualmente guardado na raiz do repositório é um pacote compactado separado.
