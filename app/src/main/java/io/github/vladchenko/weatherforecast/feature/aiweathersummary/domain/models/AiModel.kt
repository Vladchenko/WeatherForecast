package io.github.vladchenko.weatherforecast.feature.aiweathersummary.domain.models

/**
 * Available AI models for generating weather forecast summaries.
 *
 * @param id model identifier for the API.
 * @param displayName display name of the model.
 * @param provider model provider.
 */
sealed class AiModel(
    val id: String,
    val displayName: String,
    val provider: String
) {
    data object Gemma4 : AiModel(
        id = "google/gemma-4-31b-it:free",
        displayName = "Gemma 4 31B",
        provider = "Google"
    )

    data object MiniMax : AiModel(
        id = "minimax/minimax-m3.1-flash:free",     // The `:free` variant has been retired; use `minimax/minimax-m3.1-flash` (list price: $0.15/M input, $0.60/M output) instead.
        displayName = "MiniMax M3.1 Flash",
        provider = "MiniMax"
    )

    data object Qwen : AiModel(
        id = "qwen/qwen-2.5-vl-72b-instruct:free",  // This model is unavailable for free. The paid version is available now - use this slug instead: qwen/qwen-2.5-vl-72b-instruct
        displayName = "Qwen 2.5 VL 72B",
        provider = "Alibaba"
    )

    data object Flint : AiModel(
        id = "recursive/flint-v1.0:free",   // recursive/flint-v1.0:free is no longer available on OpenRouter: no provider serves this model anymore. See available models at https://openrouter.ai/models
        displayName = "Recursive: Flint",
        provider = "Recursive"
    )

    data object Nemotron : AiModel(
        id = "nvidia/nemotron-3-ultra-550b-a55b:free",
        displayName = "NVidia: Nemotron",
        provider = "NVidia"
    )

    companion object {
        /**
         * List of all available models.
         */
        val all = listOf(Gemma4, MiniMax, Qwen, Flint, Nemotron)

        /**
         * Default model.
         */
        val default = Nemotron
    }
}
