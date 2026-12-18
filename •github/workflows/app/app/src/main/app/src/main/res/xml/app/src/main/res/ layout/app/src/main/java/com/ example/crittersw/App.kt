package com.example.crittersw
import android.app.Activity
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min
const val SITE = "https://monsaba.com"
const val HOME = "$SITE/"
const val ZUKAN = "$SITE/wiki/zukan"
const val TOOLS = "$SITE/tools/"
const val GUIDE = "$SITE/wiki/"
const val EVENTS = "$SITE/wiki/guide"
const val ZOMBIE_RUSH_IMAGE_URL = "https://i.imgur.com/wFh38LM_d.webp?maxwidth=760&fidelity=grand"
const val BUFF_IMAGE_URL = "https://i.imgur.com/lSUQWQY_d.webp?maxwidth=760&fidelity=grand"
val BACKGROUND_URLS = mapOf(
    "morning" to "https://i.imgur.com/N9ItJc7_d.webp?maxwidth=760&fidelity=grand",
    "day" to "https://i.imgur.com/6woQsuX_d.webp?maxwidth=760&fidelity=grand",
    "evening" to "https://i.imgur.com/zFJItft_d.webp?maxwidth=760&fidelity=grand",
    "night" to "https://i.imgur.com/pJqdvlZ_d.webp?maxwidth=760&fidelity=grand",
    "midnight" to "https://i.imgur.com/qdhUxvK_d.webp?maxwidth=760&fidelity=grand"
)
val BOSS_IMAGE_URLS = mapOf(
    "President Zombie" to "$SITE/assets/ui-a011/2006.webp",
    "Monster Fish Zombie" to "$SITE/assets/ui-a011/2002.webp",
    "Rockstar Zombie" to "$SITE/assets/ui-a011/2003.webp",
    "Tire Zombie" to "$SITE/assets/ui-a011/2004.webp",
    "Drunk Zombie" to "$SITE/assets/ui-a011/2005.webp"
)
val EVENT_IMAGES = mapOf(
    "ラフトレース" to "$SITE/assets/home/events/trial-raft.webp",
    "遺跡探索" to "$SITE/assets/home/events/torch-1.webp",
    "ゾンビ包囲戦" to "$SITE/assets/home/events/trial-shooter.webp",
    "魔法の農場" to "$SITE/assets/home/events/cozyfarm.png",
    "釣り大会" to "$SITE/assets/home/events/fishingcontest.png",
    "お宝探し" to "$SITE/assets/home/events/pickaxe.png",
    "餌付け" to "$SITE/assets/home/events/popup-food.png",
    "貯金箱" to "$SITE/assets/home/events/popup-piggy.png",
    "フェス" to "$SITE/assets/home/events/popup-feast.png",
    "ルーレット" to "$SITE/assets/home/events/popup-spin.png"
)
class Theme(
    val name: String,
    val campName: String,
    val text: Int,
    val sub: Int,
    val border: Int,
    val widget: IntArray,
    val cards: List<IntArray>
)
object Themes {
    private fun c(s: String): Int = Color.parseColor(s)
    private fun g(a: String, b: String): IntArray = intArrayOf(c(a), c(b))
    fun bandKey(hour: Int): String = when {
        hour in 6..9 -> "morning"
        hour in 10..15 -> "day"
        hour in 16..18 -> "evening"
        hour in 19..23 -> "night"
        else -> "midnight"
    }
    val MESSAGES = mapOf(
        "morning" to listOf("おはよう！今日も頑張ろう！", "朝ごはんは食べた？", "今日もいいことあるかな？", "新しい一日の始まりだ！", "朝の空気って気持ちいいね！"),
        "day" to listOf("お昼休みだ〜！", "ちょっとひと休み♪", "おいしいもの食べたいな！", "午後も頑張ろう！", "今日は何して遊ぶ？"),
        "evening" to listOf("今日もお疲れさま！", "夕焼けがきれいだね", "そろそろキャンプの時間！", "のんびり過ごそう♪", "今日も一日ありがとう！"),
        "night" to listOf("今夜も楽しもう！", "みんなでキャンプ！", "夜はこれからだよ！", "焚き火を囲もう♪", "今日の冒険はどうだった？"),
        "midnight" to listOf("そろそろ寝る時間だよ", "いい夢を見てね♪", "夜更かししすぎないでね", "静かな夜だね……", "明日も一緒に遊ぼうね！")
    )
    val BADGE_COLORS = mapOf(
        "morning" to "#D9AFAF",
        "day" to "#83BDB5",
        "evening" to "#C98572",
        "night" to "#514477",
        "midnight" to "#29345F"
    )
    fun forHour(hour: Int): Theme = when (bandKey(hour)) {
        "morning" -> Theme(
            "朝", "☕️朝のキャンプ", c("#493C52"), c("#66566B"), c("#F2B9A6"),
            g("#FCE5D6", "#E8DDF5"),
            listOf(
                g("#FFF2E6", "#F7D8D2"), g("#F8E9F4", "#E8DDF5"),
                g("#FFF0D8", "#F5D8C7"), g("#EDE5F8", "#F8E2E8"),
                g("#E4F3F2", "#CDE8E5"), g("#FCE9D8", "#F2D0B8")
            )
        )
        "day" -> Theme(
            "昼", "🍽昼のキャンプ", c("#263F4C"), c("#526C73"), c("#9DD8D0"),
            g("#D5F0F1", "#CDE8D7"),
            listOf(
                g("#E5F7F8", "#CDEBEA"), g("#E4F5E9", "#CBE7D6"),
                g("#E4EFFB", "#D4E9F0"), g("#E7F4E8", "#D6EADB"),
                g("#F9EBD8", "#F0D9B9"), g("#F2E4F6", "#E2D2ED")
            )
        )
        "evening" -> Theme(
            "夕", "🏕夕方のキャンプ", c("#513B4B"), c("#765766"), c("#E9A18F"),
            g("#F5C7A8", "#D9B9DC"),
            listOf(
                g("#FFE0C8", "#F3C2B5"), g("#F6D7DC", "#DCC6E8"),
                g("#FFE1C2", "#E9C5D5"), g("#E8D4ED", "#F5C9BC"),
                g("#D9E9E7", "#C5DCD9"), g("#F6E1C9", "#EAC8B9")
            )
        )
        "night" -> Theme(
            "夜", "🎉夜のキャンプ", c("#FFFFFF"), c("#D9D7F0"), c("#887DC5"),
            g("#20264D", "#392C60"),
            listOf(
                g("#343B70", "#514477"), g("#3A416F", "#51416C"),
                g("#354C70", "#493D69"), g("#493D70", "#653E69"),
                g("#31565C", "#3E6468"), g("#62445D", "#754B62")
            )
        )
        else -> Theme(
            "深夜", "💤深夜のキャンプ", c("#E8ECFF"), c("#AEBBE8"), c("#53649B"),
            g("#0B1028", "#171D3D"),
            listOf(
                g("#202B50", "#29345F"), g("#252B4D", "#34345E"),
                g("#1D3652", "#294365"), g("#30294F", "#44335F"),
                g("#1C414B", "#28535A"), g("#40304F", "#55375E")
            )
        )
    }
}
class Tile(
    val title: String,
    val value: String,
    val colors: IntArray,
    val emoji: String,
    val imageUrl: String?,
    val highlight: Boolean
)
class Boss(val key: String, val jp: String)
object Schedule {
    val JST: ZoneId = ZoneId.of("Asia/Tokyo")
    const val MIN = 60_000L
    const val HOUR = 3_600_000L
    const val DAY = 86_400_000L
    fun jst(y: Int, m: Int, d: Int, h: Int = 0): Long =
        ZonedDateTime.of(y, m, d, h, 0, 0, 0, JST).toInstant().toEpochMilli()
    fun zdt(ms: Long): ZonedDateTime = Instant.ofEpochMilli(ms).atZone(JST)
    fun countdown(target: Long, now: Long): String {
        val ms = target - now
        if (ms <= 0) return "まもなく"
        val d = ms / DAY
        val h = (ms % DAY) / HOUR
        val m = (ms % HOUR) / MIN
        return if (d > 0) "あと${d}日${h}時間" else "あと${h}時間${m}分"
    }
    private val MAIN_EVENTS = listOf("ラフトレース", "遺跡探索", "ゾンビ包囲戦", "魔法の農場", "釣り大会", "お宝探し")
    private val MAIN_ANCHOR = jst(2026, 12, 14, 9)
    private const val MAIN_ANCHOR_INDEX = 5L
    class MainInfo(val current: String, val next: String, val nextStart: Long, val remaining: String)
    fun main(now: Long): MainInfo {
        val cycle = Math.floorDiv(now - MAIN_ANCHOR, 3 * DAY)
        val n = MAIN_EVENTS.size.toLong()
        val index = Math.floorMod(MAIN_ANCHOR_INDEX + cycle, n).toInt()
        val nextIndex = (index + 1) % MAIN_EVENTS.size
        val nextStart = MAIN_ANCHOR + (cycle + 1) * 3 * DAY
        return MainInfo(MAIN_EVENTS[index], MAIN_EVENTS[nextIndex], nextStart, countdown(nextStart, now))
    }
    private val PAID_EVENTS = listOf("餌付け", "貯金箱", "フェス", "ルーレット")
    private val PAID_ANCHOR = jst(2026, 12, 15, 9)
    class PaidInfo(val name: String, val nextStart: Long, val endRemaining: String)
    fun paid(now: Long): PaidInfo {
        val days = Math.floorDiv(now - PAID_ANCHOR, DAY)
        val cycle = Math.floorDiv(days, 3L)
        val index = Math.floorMod(cycle, PAID_EVENTS.size.toLong()).toInt()
        val nextStart = PAID_ANCHOR + (cycle + 1) * 3 * DAY
        return PaidInfo(PAID_EVENTS[index], nextStart, countdown(nextStart, now))
    }
    fun buff(now: Long): String {
        val weeks = listOf("弁当2倍・与ダメージ増加", "ピカピカ2倍・ボスダメージ増加", "餌付け2倍・ドリンク割引")
        val anchor = jst(2026, 12, 14, 0)
        val week = Math.floorDiv(now - anchor, 7 * DAY)
        return weeks[Math.floorMod(week, 3L).toInt()]
    }
    class RushInfo(val title: String, val value: String, val endAt: Long?)
    fun rush(now: Long): RushInfo {
        val hours = intArrayOf(2, 6, 10, 14, 18, 22)
        var activeEnd: Long? = null
        var next: Long? = null
        val today = zdt(now).toLocalDate()
        for (offset in -1..2) {
            val date = today.plusDays(offset.toLong())
            for (hour in hours) {
                val start = date.atTime(hour, 0).atZone(JST).toInstant().toEpochMilli()
                val end = start + 3 * HOUR
                if (start <= now && now < end) activeEnd = end
                val n = next
                if (start > now && (n == null || start < n)) next = start
            }
        }
        val ae = activeEnd
        if (ae != null) {
            return RushInfo("開催中", "終了まで " + countdown(ae, now), ae)
        }
        val n = next
        return RushInfo("次回開催", if (n != null) "開始まで " + countdown(n, now) else "確認中", null)
    }
    private val BOSSES = listOf(
        Boss("President Zombie", "社長ゾンビ"),
        Boss("Monster Fish Zombie", "怪魚ゾンビ"),
        Boss("Rockstar Zombie", "スターゾンビ"),
        Boss("Tire Zombie", "タイヤゾンビ"),
        Boss("Drunk Zombie", "酔っぱらいゾンビ")
    )
    private val BOSS_ANCHOR = jst(2026, 12, 2, 9)
    class BossInfo(val boss: Boss, val end: Long)
    fun boss(now: Long): BossInfo {
        val day = Math.floorDiv(now - BOSS_ANCHOR, DAY)
        val cycle = Math.floorDiv(day, 2L)
        val index = Math.floorMod(cycle, BOSSES.size.toLong()).toInt()
        val start = BOSS_ANCHOR + cycle * 2 * DAY
        return BossInfo(BOSSES[index], start + 2 * DAY)
    }
    class Alert(val text: String, val remaining: String)
    private class AlertWindow(val start: Int, val end: Int, val countdownEnd: Int, val text: String)
    fun headerAlert(now: Long): Alert? {
        val z = zdt(now)
        val secondsNow = z.hour * 3600 + z.minute * 60 + z.second
        val main = main(now)
        val next = zdt(main.nextStart)
        val isMainEndDay = next.toLocalDate() == z.toLocalDate() && next.hour == 9
        val prefix = if (isMainEndDay) "イベント・" else ""
        val h = 3600
        val m = 60
        val windows = listOf(
            AlertWindow(8 * h, 8 * h + 45 * m, 9 * h, "⚠️" + prefix + "ボスラリー・デイリー・餌やり"),
            AlertWindow(8 * h + 45 * m, 9 * h, 9 * h, "⚠️" + prefix + "ゾンラ・ボスラリー・デイリー・餌やり"),
            AlertWindow(12 * h + 45 * m, 13 * h, 13 * h, "⚠️ゾンラ"),
            AlertWindow(16 * h + 45 * m, 17 * h, 17 * h, "⚠️ゾンラ"),
            AlertWindow(20 * h + 45 * m, 21 * h, 21 * h, "⚠️ゾンラ"),
            AlertWindow(45 * m, 60 * m, 60 * m, "⚠️ゾンラ"),
            AlertWindow(4 * h + 45 * m, 5 * h, 5 * h, "⚠️ゾンラ")
        )
        for (w in windows) {
            if (secondsNow >= w.start && secondsNow < w.end) {
                val remaining = w.countdownEnd - secondsNow
                val minutes = (remaining + 59) / 60
                return Alert(w.text, "あと${minutes}分")
            }
        }
        return null
    }
    fun buildTiles(now: Long, theme: Theme): List<Tile> {
        val main = main(now)
        val paid = paid(now)
        val rush = rush(now)
        val boss = boss(now)
        val buff = buff(now)
        val hour = zdt(now).hour
        val mainDiff = main.nextStart - now
        val mainAlert = mainDiff > 0 && mainDiff <= HOUR
        val rushEnd = rush.endAt
        val rushAlert = rushEnd != null && (rushEnd - now) in 1..(30 * MIN)
        val bossAlert = hour in 8..8
        val paidDiff = paid.nextStart - now
        val paidAlert = paidDiff > 0 && paidDiff <= HOUR
        return listOf(
            Tile("メイン", main.current + "\n終了まで " + main.remaining, theme.cards[0], "🎯", EVENT_IMAGES[main.current], mainAlert),
            Tile("課金", paid.name + "\n終了まで " + paid.endRemaining, theme.cards[1], "🎁", EVENT_IMAGES[paid.name], paidAlert),
            Tile("ゾンビラッシュ", rush.title + "\n" + rush.value, theme.cards[2], "⚔️", ZOMBIE_RUSH_IMAGE_URL, rushAlert),
            Tile("今週のバフ", buff, theme.cards[3], "✨", BUFF_IMAGE_URL, false),
            Tile(
                if (bossAlert) "ボスラリー！" else "ボスラリー",
                if (bossAlert) "まもなく更新" else "交代まで\n" + countdown(boss.end, now),
                if (bossAlert) intArrayOf(0xFFFFD36A.toInt(), 0xFFFF9B4A.toInt()) else theme.cards[4],
                "👾", BOSS_IMAGE_URLS[boss.boss.key], bossAlert
            ),
            Tile("メイン（予定）", main.next + "\n" + main.remaining, theme.cards[5], "⏭️", EVENT_IMAGES[main.next], false)
        )
    }
}
object Net {
    private const val UA =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"
    @Volatile private var failStreak = 0
    @Volatile private var blockedUntil = 0L
    private fun fetch(url: String, referer: String?, accept: String): ByteArray? {
        if (System.currentTimeMillis() < blockedUntil) return null
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 12000
                setRequestProperty("User-Agent", UA)
                setRequestProperty("Accept", accept)
                if (referer != null) setRequestProperty("Referer", referer)
            }
            if (conn.responseCode !in 200..299) return null
            val bytes = conn.inputStream.use { it.readBytes() }
            failStreak = 0
            return bytes
        } catch (e: Exception) {
            failStreak++
            if (failStreak >= 3) {
                blockedUntil = System.currentTimeMillis() + 120_000L
                failStreak = 0
            }
            return null
        } finally {
            conn?.disconnect()
        }
    }
    fun getString(url: String): String? =
        fetch(url, null, "text/html,*/*;q=0.8")?.toString(Charsets.UTF_8)
    fun getBytes(url: String, referer: String): ByteArray? =
        fetch(url, referer, "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
}
object ImageStore {
    private fun dir(ctx: Context): File = File(ctx.filesDir, "img").apply { mkdirs() }
    private fun md5(s: String): String =
        MessageDigest.getInstance("MD5").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
    private fun fileFor(ctx: Context, url: String): File = File(dir(ctx), md5(url))
    fun isCached(ctx: Context, url: String): Boolean {
        val f = fileFor(ctx, url)
        return f.exists() && f.length() > 0
    }
    fun get(ctx: Context, url: String?, allowNetwork: Boolean): Bitmap? {
        if (url.isNullOrEmpty()) return null
        val f = fileFor(ctx, url)
        if (f.exists()) {
            val cached = BitmapFactory.decodeFile(f.path)
            if (cached != null) return cached
            f.delete()
        }
        if (!allowNetwork) return null
        val referers = listOf(ZUKAN, HOME)
        for (attempt in 0 until 3) {
            val bytes = Net.getBytes(url, referers[attempt % referers.size]) ?: continue
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: continue
            try {
                f.writeBytes(bytes)
            } catch (e: Exception) {
            }
            return bmp
        }
        return null
    }
}
class Critter(val slug: String, val jp: String, val image: String)
object CritterRepo {
    private fun file(ctx: Context) = File(ctx.filesDir, "critters.tsv")
    private fun attr(tag: String, name: String): String {
        val re = Regex("(?:^|\\s)" + Regex.escape(name) + "\\s*=\\s*[\"']([^\"']*)[\"']", RegexOption.IGNORE_CASE)
        return re.find(tag)?.groupValues?.get(1) ?: ""
    }
    private fun decodeHtml(s: String): String = s
        .replace("&amp;", "&").replace("&quot;", "\"")
        .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")
    private fun encodeUri(s: String): String {
        val keep = ";,/?:@&=+\$-_.!~*'()#%"
        val sb = StringBuilder()
        for (b in s.toByteArray(Charsets.UTF_8)) {
            val v = b.toInt() and 0xFF
            val ch = v.toChar()
            if (v < 128 && (ch.isLetterOrDigit() || keep.indexOf(ch) >= 0)) sb.append(ch)
            else sb.append('%').append("%02X".format(v))
        }
        return sb.toString()
    }
    private fun normalizeUrl(raw: String): String {
        var s = decodeHtml(raw.trim())
        if (s.isEmpty() || s.startsWith("data:") || s.startsWith("blob:")) return ""
        s = s.replace(Regex("\\s*/\\s*"), "/")
        if (Regex("^https?://", RegexOption.IGNORE_CASE).containsMatchIn(s)) {
            return encodeUri(s.replaceFirst("http://", "https://"))
        }
        s = s.replace(Regex("^(\\.\\./)+"), "")
        s = s.replace(Regex("^\\.?/"), "")
        s = s.replace(Regex("^/+"), "")
        return SITE + "/" + encodeUri(s)
    }
    private fun imageSource(imgTag: String): String {
        val src = attr(imgTag, "data-src").ifEmpty {
            attr(imgTag, "data-lazy-src").ifEmpty {
                attr(imgTag, "data-original").ifEmpty { attr(imgTag, "src") }
            }
        }
        if (src.isNotEmpty()) return src
        val srcset = attr(imgTag, "data-srcset").ifEmpty { attr(imgTag, "srcset") }
        if (srcset.isNotEmpty()) {
            val last = srcset.split(",").last().trim()
            return last.split(Regex("\\s+"))[0]
        }
        return ""
    }
    private fun fetchFromSite(): List<Critter> {
        var html: String? = null
        for (attempt in 0 until 3) {
            html = Net.getString(ZUKAN)
            if (html != null && html.length > 1000) break
        }
        if (html == null) return emptyList()
        val cardRe = Regex(
            """<a\b(?=[^>]*\bclass=["'][^"']*\bf1-card\b)[^>]*>[\s\S]*?</a>""",
            RegexOption.IGNORE_CASE
        )
        val imgRe = Regex("<img\\b[^>]*>", RegexOption.IGNORE_CASE)
        val seen = HashSet<String>()
        val list = ArrayList<Critter>()
        for (m in cardRe.findAll(html)) {
            val tag = m.value
            val slug = attr(tag, "data-slug")
            val jp = attr(tag, "data-jp")
            val en = attr(tag, "data-en")
            val img = imgRe.find(tag)?.value ?: continue
            if (slug.isEmpty() || jp.isEmpty()) continue
            val src = imageSource(img)
            if (src.isEmpty()) continue
            val image = normalizeUrl(src)
            if (image.isEmpty()) continue
            val key = en.ifEmpty { slug }
            if (!seen.add(key)) continue
            list.add(Critter(slug, decodeHtml(jp), image))
        }
        return list
    }
    private fun loadCache(ctx: Context): List<Critter> {
        val f = file(ctx)
        if (!f.exists()) return emptyList()
        return try {
            f.readLines().mapNotNull { line ->
                val p = line.split('\t')
                if (p.size == 3) Critter(p[0], p[1], p[2]) else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    private fun list(ctx: Context, allowNetwork: Boolean): List<Critter> {
        val f = file(ctx)
        val cached = loadCache(ctx)
        val stale = !f.exists() || System.currentTimeMillis() - f.lastModified() > 6 * 3_600_000L
        if (allowNetwork && (cached.size < 4 || stale)) {
            val fresh = fetchFromSite()
            if (fresh.size >= 4) {
                try {
                    f.writeText(fresh.joinToString("\n") { it.slug + "\t" + it.jp + "\t" + it.image })
                } catch (e: Exception) {
                }
                return fresh
            }
        }
        return cached
    }
    fun pick4(ctx: Context, allowNetwork: Boolean): List<Critter> {
        val all = list(ctx, allowNetwork)
        var pool = all
        if (!allowNetwork) {
            val cachedOnes = all.filter { ImageStore.isCached(ctx, it.image) }
            if (cachedOnes.size >= 4) pool = cachedOnes
        }
        return pool.shuffled().take(4)
    }
}
class RenderOutput(val main: Bitmap, val strips: List<Bitmap>)
object Renderer {
    const val W = 360f
    const val S = 2.5f          // 解像度倍率
    const val STRIP_H = 52f     // 下部ボタン帯の高さ
    private val BLACK: Typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    private val REGULAR: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
    fun render(ctx: Context, heightUnits: Float, allowNetwork: Boolean): RenderOutput {
        val h = heightUnits.coerceIn(330f, 560f)
        val full = Bitmap.createBitmap((W * S).toInt(), (h * S).toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(full)
        c.scale(S, S)
        drawAll(ctx, c, h, allowNetwork)
        val stripTop = ((h - STRIP_H) * S).toInt()
        val main = Bitmap.createBitmap(full, 0, 0, full.width, stripTop)
        val sliceW = full.width / 5
        val stripH = full.height - stripTop
        val strips = (0 until 5).map { Bitmap.createBitmap(full, it * sliceW, stripTop, sliceW, stripH) }
        full.recycle()
        return RenderOutput(main, strips)
    }
    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    private fun stroke(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
    }
    private fun grad(r: RectF, colors: IntArray) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(r.left, r.top, r.right, r.bottom, colors[0], colors[1], Shader.TileMode.CLAMP)
    }
    private fun textPaint(size: Float, color: Int, tf: Typeface, align: Paint.Align) =
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            textSize = size
            this.color = color
            typeface = tf
            textAlign = align
            isLinearText = true
        }
        private fun drawFit(
        c: Canvas, text: String, x: Float, baseline: Float, maxW: Float,
        size: Float, color: Int, align: Paint.Align, tf: Typeface = BLACK
    ) {
        val p = textPaint(size, color, tf, align)
        val w = p.measureText(text)
        if (w > maxW) p.textSize = max(size * 0.4f, size * maxW / w)
        c.drawText(text, x, baseline, p)
    }
    private fun baselineFor(p: Paint, centerY: Float): Float {
        val fm = p.fontMetrics
        return centerY - (fm.ascent + fm.descent) / 2f
    }
    private fun drawCentered(c: Canvas, text: String, cx: Float, cy: Float, size: Float, color: Int, tf: Typeface = BLACK) {
        val p = textPaint(size, color, tf, Paint.Align.CENTER)
        c.drawText(text, cx, baselineFor(p, cy), p)
    }
    private fun drawWrapped(
        c: Canvas, text: String, x: Float, y: Float, w: Float, maxH: Float,
        startSize: Float, minSize: Float, color: Int
    ) {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = BLACK
            this.color = color
            isLinearText = true
        }
        var size = startSize
        var layout: StaticLayout
        while (true) {
            p.textSize = size
            layout = StaticLayout.Builder.obtain(text, 0, text.length, p, w.toInt())
                .setMaxLines(4)
                .build()
            if (layout.height <= maxH || size <= minSize) break
            size -= 0.5f
        }
        c.save()
        c.translate(x, y)
        layout.draw(c)
        c.restore()
    }
    private fun drawFitBitmap(c: Canvas, bmp: Bitmap, box: RectF) {
        val scale = min(box.width() / bmp.width, box.height() / bmp.height)
        val w = bmp.width * scale
        val h = bmp.height * scale
        val l = box.centerX() - w / 2f
        val t = box.centerY() - h / 2f
        c.drawBitmap(bmp, null, RectF(l, t, l + w, t + h), bitmapPaint)
    }
    private fun drawCoverBitmap(c: Canvas, bmp: Bitmap, box: RectF) {
        val scale = max(box.width() / bmp.width, box.height() / bmp.height)
        val sw = box.width() / scale
        val sh = box.height() / scale
        val sx = (bmp.width - sw) / 2f
        val sy = (bmp.height - sh) / 2f
        val src = Rect(sx.toInt(), sy.toInt(), (sx + sw).toInt(), (sy + sh).toInt())
        c.drawBitmap(bmp, src, box, bitmapPaint)
    }
    private fun badge(
        c: Canvas, text: String, left: Float, top: Float, width: Float, height: Float,
        size: Float, fillColor: Int, radius: Float
    ) {
        val r = RectF(left, top, left + width, top + height)
        c.drawRoundRect(r, radius, radius, fill(fillColor))
        val border = RectF(r)
        border.inset(0.75f, 0.75f)
        c.drawRoundRect(border, radius, radius, stroke(Color.argb(230, 255, 255, 255), 1.5f))
        val p = textPaint(size, Color.WHITE, BLACK, Paint.Align.CENTER)
        val maxW = width - 8f
        val tw = p.measureText(text)
        if (tw > maxW) p.textSize = max(size * 0.5f, size * maxW / tw)
        p.setShadowLayer(1.2f, 0f, 0.6f, 0x66000000)
        c.drawText(text, r.centerX(), baselineFor(p, r.centerY()), p)
    }
    private fun drawAll(ctx: Context, c: Canvas, h: Float, allowNetwork: Boolean) {
        val nowMs = System.currentTimeMillis()
        val z = Schedule.zdt(nowMs)
        val theme = Themes.forHour(z.hour)
        val band = Themes.bandKey(z.hour)
        val card = RectF(0f, 0f, W, h)
        c.drawRoundRect(card, 22f, 22f, grad(card, theme.widget))
        val alert = Schedule.headerAlert(nowMs)
        if (alert != null) {
            drawFit(c, alert.text + " " + alert.remaining, 14f, 31f, 272f, 22f, 0xFFE65B28.toInt(), Paint.Align.LEFT)
        } else {
            drawFit(c, "Crush Of Critters🎄", 14f, 32f, 272f, 28f, theme.text, Paint.Align.LEFT)
        }
        val youbi = listOf("月", "火", "水", "木", "金", "土", "日")[z.dayOfWeek.value - 1]
        drawFit(c, "${z.monthValue}/${z.dayOfMonth}($youbi)", 346f, 30f, 62f, 11f, theme.sub, Paint.Align.RIGHT)
        val row1 = h - 175f
        val row2 = h - 111f
        val linkY = h - 47f
        val tTop = 44f
        val tBottom = row1 - 6f
        val box = RectF(10f, tTop, 350f, tBottom)
        val badgeRgb = Color.parseColor(Themes.BADGE_COLORS.getValue(band))
        val badgeColor = (0x8C shl 24) or (badgeRgb and 0xFFFFFF)
        c.save()
        c.clipPath(Path().apply { addRoundRect(box, 12f, 12f, Path.Direction.CW) })
        val bg = ImageStore.get(ctx, BACKGROUND_URLS[band], allowNetwork)
        if (bg != null) drawCoverBitmap(c, bg, box) else c.drawRect(box, grad(box, theme.cards[0]))
        c.restore()
        c.drawRoundRect(box, 12f, 12f, stroke(theme.border, 1f))
        run {
            val p = textPaint(12f, Color.WHITE, BLACK, Paint.Align.LEFT)
            val w = min(p.measureText(theme.campName) + 18f, 200f)
            badge(c, theme.campName, 16f, tTop + 4f, w, 18f, 12f, badgeColor, 7f)
        }
        val messages = Themes.MESSAGES[band].orEmpty()
        if (messages.isNotEmpty()) {
            val msg = messages.random()
            val p = textPaint(10f, Color.WHITE, BLACK, Paint.Align.LEFT)
            val w = min(p.measureText(msg) + 18f, 230f)
            badge(c, msg, 344f - w, tBottom - 24f, w, 16f, 10f, badgeColor, 7f)
        }
        val regionTop = tTop + 26f
        val regionBottom = tBottom - 28f
        val region = regionBottom - regionTop
        val sz = max(24f, min(70f, region - 20f))
        val blockH = sz + 4f + 16f
        val blockTop = regionTop + max(0f, (region - blockH) / 2f)
        val critters = CritterRepo.pick4(ctx, allowNetwork)
        for (i in 0 until 4) {
            val cx = 10f + 340f * (i + 0.5f) / 4f
            val t = critters.getOrNull(i)
            if (t != null) {
                val img = ImageStore.get(ctx, t.image, allowNetwork)
                val imgBox = RectF(cx - sz / 2f, blockTop, cx + sz / 2f, blockTop + sz)
                if (img != null) drawFitBitmap(c, img, imgBox)
                else drawCentered(c, "🐾", cx, imgBox.centerY(), 28f, Color.WHITE)
                badge(c, t.jp, cx - 35f, blockTop + sz + 4f, 70f, 16f, 9f, badgeColor, 5f)
            } else {
                drawCentered(c, "🐾", cx, blockTop + sz / 2f, 28f, Color.WHITE)
            }
        }
        val tiles = Schedule.buildTiles(nowMs, theme)
        for (i in tiles.indices) {
            val col = i % 3
            val rowY = if (i < 3) row1 else row2
            val x = 10f + col * 116f
            val img = ImageStore.get(ctx, tiles[i].imageUrl, allowNetwork)
            drawTile(c, x, rowY, tiles[i], theme, img)
        }
        val labels = listOf("図鑑", "ツール", "更新", "攻略", "イベント")
        for (i in labels.indices) {
            val bx = 10f + i * 71f
            val outer = RectF(bx, linkY, bx + 56f, linkY + 30f)
            c.drawRoundRect(outer, 9f, 9f, fill(theme.border))
            val inner = RectF(outer)
            inner.inset(1f, 1f)
            c.drawRoundRect(inner, 8f, 8f, fill(theme.cards[1][0]))
            val p = textPaint(if (i == 4) 8f else 9.5f, theme.text, BLACK, Paint.Align.CENTER)
            val tw = p.measureText(labels[i])
            if (tw > 48f) p.textSize = p.textSize * 48f / tw
            c.drawText(labels[i], outer.centerX(), baselineFor(p, outer.centerY()), p)
        }
        drawFit(c, "monsaba.com  |  ${theme.name}", W / 2f, h - 6f, 200f, 7.5f, theme.sub, Paint.Align.CENTER, REGULAR)
    }
    private fun drawTile(c: Canvas, x: Float, y: Float, t: Tile, theme: Theme, img: Bitmap?) {
        val w = 108f
        val h = 58f
        val hi = t.highlight
        val outer = RectF(x, y, x + w, y + h)
        c.drawRoundRect(outer, 12f, 12f, fill(if (hi) 0xFFFF3333.toInt() else theme.border))
        val inner = RectF(outer)
        inner.inset(1f, 1f)
        val colors = if (hi) intArrayOf(0xFFFFE1E1.toInt(), 0xFFFFC4C4.toInt()) else t.colors
        c.drawRoundRect(inner, 11f, 11f, grad(inner, colors))
        val iconBox = RectF(x + 5f, y + (h - 29f) / 2f, x + 34f, y + (h + 29f) / 2f)
        if (img != null) drawFitBitmap(c, img, iconBox)
        else drawCentered(c, t.emoji, iconBox.centerX(), iconBox.centerY(), 22f, theme.text)
        val tx = x + 38f
        val tw = w - 38f - 5f
        val titleColor = if (hi) 0xFFC00000.toInt() else theme.sub
        val bodyColor = if (hi) 0xFFC00000.toInt() else theme.text
        drawFit(c, t.title, tx, y + 14f, tw, 9f, titleColor, Paint.Align.LEFT)
        drawWrapped(c, t.value, tx, y + 19f, tw, h - 19f - 3f, 10f, 5.5f, bodyColor)
    }
}
object WidgetUpdater {
    private const val TAG = "CrittersWidget"
    const val ACTION_REFRESH = "com.example.crittersw.ACTION_REFRESH"
        fun update(ctx: Context, allowNetwork: Boolean) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, CrittersWidgetProvider::class.java))
        for (id in ids) {
            try {
                val out = Renderer.render(ctx, heightUnits(ctx, mgr, id), allowNetwork)
                mgr.updateAppWidget(id, buildViews(ctx, out))
            } catch (e: Throwable) {
                Log.e(TAG, "widget update failed", e)
            }
        }
    }
        private fun heightUnits(ctx: Context, mgr: AppWidgetManager, id: Int): Float {
        val o = mgr.getAppWidgetOptions(id)
        val land = ctx.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val w = o.getInt(if (land) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val h = o.getInt(if (land) AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
        return if (w <= 0 || h <= 0) 375f else Renderer.W * h / w
    }
    private fun urlIntent(ctx: Context, code: Int, url: String): PendingIntent {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(ctx, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
    private fun refreshIntent(ctx: Context): PendingIntent {
        val intent = Intent(ctx, CrittersWidgetProvider::class.java).setAction(ACTION_REFRESH)
        return PendingIntent.getBroadcast(ctx, 99, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
    private fun buildViews(ctx: Context, out: RenderOutput): RemoteViews {
        val rv = RemoteViews(ctx.packageName, R.layout.widget_layout)
        rv.setImageViewBitmap(R.id.img_main, out.main)
        rv.setOnClickPendingIntent(R.id.img_main, urlIntent(ctx, 10, HOME))
        val buttonIds = intArrayOf(R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4)
        val targets = listOf(ZUKAN, TOOLS, null, GUIDE, EVENTS)
        for (i in buttonIds.indices) {
            rv.setImageViewBitmap(buttonIds[i], out.strips[i])
            val url = targets[i]
            rv.setOnClickPendingIntent(
                buttonIds[i],
                if (url != null) urlIntent(ctx, 20 + i, url) else refreshIntent(ctx)
            )
        }
        return rv
    }
}
class CrittersWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetUpdater.ACTION_REFRESH) {
            renderLocal(context)
            UpdateWorker.enqueueNow(context)
        }
    }
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        renderLocal(context)
        UpdateWorker.enqueueNow(context)
    }
    override fun onAppWidgetOptionsChanged(
        context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        renderLocal(context)
    }
    override fun onEnabled(context: Context) {
        UpdateWorker.schedulePeriodic(context)
    }
    override fun onDisabled(context: Context) {
        UpdateWorker.cancelPeriodic(context)
    }
        private fun renderLocal(context: Context) {
        val pending = goAsync()
        val app = context.applicationContext
        Thread {
            try {
                WidgetUpdater.update(app, false)
            } finally {
                pending.finish()
            }
        }.start()
    }
}
class UpdateWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        WidgetUpdater.update(applicationContext, true)
        return Result.success()
    }
    companion object {
        private const val PERIODIC = "critters_periodic"
        private const val NOW = "critters_now"
        fun schedulePeriodic(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<UpdateWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(ctx)
                .enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, req)
        }
        fun cancelPeriodic(ctx: Context) {
            WorkManager.getInstance(ctx).cancelUniqueWork(PERIODIC)
        }
        fun enqueueNow(ctx: Context) {
            val req = OneTimeWorkRequestBuilder<UpdateWorker>().build()
            WorkManager.getInstance(ctx).enqueueUniqueWork(NOW, ExistingWorkPolicy.KEEP, req)
        }
    }
}
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UpdateWorker.schedulePeriodic(this)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        layout.addView(TextView(this).apply {
            text = "Crush Of Critters ウィジェット"
            textSize = 22f
        })
        layout.addView(TextView(this).apply {
            textSize = 15f
            setPadding(0, pad / 2, 0, pad / 2)
            text = "【ウィジェットの追加方法】\n" +
                "1. ホーム画面の空いている場所を長押し\n" +
                "2. 「ウィジェット」を選ぶ\n" +
                "3. 「Crush Of Critters Widget」をホーム画面へドラッグ\n\n" +
                "・サイズは 4×4 前後がおすすめです\n" +
                "・「更新」ボタンで、すぐに再取得できます\n" +
                "・時刻は日本時間(JST)で計算します\n" +
                "・Androidの仕様上、表示の自動更新は約15分おきです"
        })
        layout.addView(Button(this).apply {
            text = "ウィジェットを今すぐ更新"
            setOnClickListener {
                UpdateWorker.enqueueNow(this@MainActivity)
                Toast.makeText(this@MainActivity, "更新を依頼しました", Toast.LENGTH_SHORT).show()
            }
        })
        setContentView(
            ScrollView(this).apply {
                addView(layout, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            }
        )
    }
}
