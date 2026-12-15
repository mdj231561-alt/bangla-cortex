package com.example.domain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class MarketSimulator(scope: CoroutineScope) {

    companion object {
        private const val MAX_CANDLES = 40
        private const val TICKS_PER_CANDLE = 6
        private const val TICK_INTERVAL_MS = 650L
    }

    private val momentumByAsset = mutableMapOf<MarketAsset, Double>()
    private var tickCount = 0

    private val _candlesByAsset = MutableStateFlow(generateInitialCandles())
    val candlesByAsset: StateFlow<Map<MarketAsset, List<CandleStick>>> = _candlesByAsset.asStateFlow()

    init {
        scope.launch {
            while (isActive) {
                delay(TICK_INTERVAL_MS)
                stepMarket()
            }
        }
    }

    private fun generateInitialCandles(): Map<MarketAsset, List<CandleStick>> {
        val now = System.currentTimeMillis()
        return MarketAsset.entries.associateWith { asset ->
            val list = mutableListOf<CandleStick>()
            var price = asset.basePrice
            var momentum = 0.0
            for (i in MAX_CANDLES downTo 1) {
                val open = price
                var high = open
                var low = open
                var close = open
                repeat(TICKS_PER_CANDLE) {
                    val pullToBase = (asset.basePrice - close) * 0.02
                    momentum = momentum * 0.65 + (Random.nextDouble(-1.0, 1.0) * asset.tickVolatility) + pullToBase
                    close = (close + momentum * 0.55).coerceAtLeast(asset.basePrice * 0.65)
                    high = max(high, close + Random.nextDouble(0.0, asset.tickVolatility * 0.35))
                    low = min(low, close - Random.nextDouble(0.0, asset.tickVolatility * 0.35))
                }
                list.add(
                    CandleStick(
                        open = open,
                        high = high,
                        low = low,
                        close = close,
                        timestamp = now - (i * TICKS_PER_CANDLE * TICK_INTERVAL_MS)
                    )
                )
                price = close
            }
            momentumByAsset[asset] = momentum
            list
        }
    }

    private fun stepMarket() {
        tickCount++
        val startNewCandle = (tickCount % TICKS_PER_CANDLE == 0)
        val currentMap = _candlesByAsset.value
        val updatedMap = MarketAsset.entries.associateWith { asset ->
            val candles = currentMap[asset].orEmpty().toMutableList()
            val last = candles.lastOrNull() ?: CandleStick(
                open = asset.basePrice,
                high = asset.basePrice,
                low = asset.basePrice,
                close = asset.basePrice,
                timestamp = System.currentTimeMillis()
            )
            val prevMomentum = momentumByAsset[asset] ?: 0.0
            val meanRevert = (asset.basePrice - last.close) * 0.018
            val noise = Random.nextDouble(-1.0, 1.0) * asset.tickVolatility
            val nextMomentum = prevMomentum * 0.68 + noise + meanRevert
            momentumByAsset[asset] = nextMomentum

            val nextClose = (last.close + nextMomentum * 0.58).coerceAtLeast(asset.basePrice * 0.65)
            if (startNewCandle) {
                val open = last.close
                val newCandle = CandleStick(
                    open = open,
                    high = max(open, nextClose),
                    low = min(open, nextClose),
                    close = nextClose,
                    timestamp = System.currentTimeMillis()
                )
                candles.add(newCandle)
                if (candles.size > MAX_CANDLES) {
                    candles.removeAt(0)
                }
            } else {
                val updatedLast = last.copy(
                    high = max(last.high, nextClose),
                    low = min(last.low, nextClose),
                    close = nextClose
                )
                if (candles.isNotEmpty()) {
                    candles[candles.lastIndex] = updatedLast
                }
            }
            candles.toList()
        }
        _candlesByAsset.value = updatedMap
    }
}
