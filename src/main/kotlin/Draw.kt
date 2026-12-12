import days.Day
import guru.nidi.graphviz.attribute.Color
import guru.nidi.graphviz.attribute.Label
import guru.nidi.graphviz.attribute.Style
import guru.nidi.graphviz.engine.Format
import guru.nidi.graphviz.engine.Graphviz
import guru.nidi.graphviz.model.Factory.mutGraph
import guru.nidi.graphviz.model.Factory.mutNode
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

data class RGB(val r: Int, val g: Int, val b: Int) {
    init {
        require(r in 0..255 && g in 0..255 && b in 0..255) { "RGB components must be in 0..255: $this" }
    }

    fun toInt(): Int = (r shl 16) or (g shl 8) or b

    /** Perceived brightness below half, so light text reads better on it. */
    fun isDark(): Boolean = 0.299 * r + 0.587 * g + 0.114 * b < 128

    companion object {
        val BLACK = RGB(0, 0, 0)
        val WHITE = RGB(255, 255, 255)
        val GRAY = RGB(128, 128, 128)
        val RED = RGB(255, 0, 0)
        val GREEN = RGB(0, 255, 0)
        val BLUE = RGB(0, 0, 255)
        val YELLOW = RGB(255, 255, 0)
    }
}

private const val MIN_EXTENT = 10

/**
 * Plots [points] onto a PNG saved to `./output/<day>/<KIND><inputId>-<name>.png` and logs its path.
 *
 * The canvas covers the bounding box of all points, but at least (-10, -10)..(10, 10), so the
 * zero axes are always visible. Coordinates may be negative; y grows downward, matching [Grid].
 */
fun Day.drawPoints(
    name: String,
    points: List<Pair<Vector, RGB>>,
    background: RGB = RGB.BLACK,
    axis: RGB = RGB.GRAY,
): File {
    val xs = points.map { it.first.x } + listOf(-MIN_EXTENT, MIN_EXTENT)
    val ys = points.map { it.first.y } + listOf(-MIN_EXTENT, MIN_EXTENT)
    val minX = xs.min()
    val minY = ys.min()
    val width = xs.max() - minX + 1
    val height = ys.max() - minY + 1

    val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    val g = img.createGraphics()
    g.color = java.awt.Color(background.toInt())
    g.fillRect(0, 0, width, height)
    g.dispose()

    val axisRgb = axis.toInt()
    for (x in 0..<width) img.setRGB(x, -minY, axisRgb)
    for (y in 0..<height) img.setRGB(-minX, y, axisRgb)

    for ((v, color) in points) img.setRGB(v.x - minX, v.y - minY, color.toInt())

    val file = outputFile(name)
    ImageIO.write(img, "png", file)
    logSaved(file)
    return file
}

/**
 * Renders a graph with Graphviz (needs the `dot` program, e.g. `brew install graphviz`) and saves
 * it like [drawPoints].
 *
 * [adjacency] maps each vertex to its neighbours; vertices that only appear as neighbours are drawn
 * too. [labels] and [colors] override the text and fill colour of individual vertices. When
 * [directed] is false, a-b and b-a are drawn as a single line.
 */
fun Day.drawGraph(
    name: String,
    adjacency: Map<String, Collection<String>>,
    labels: Map<String, String> = emptyMap(),
    colors: Map<String, RGB> = emptyMap(),
    defaultColor: RGB = RGB.WHITE,
    directed: Boolean = true,
): File {
    val vertices = (adjacency.keys + adjacency.values.flatten()).toSortedSet()
    val graph = mutGraph(name).setDirected(directed)
    graph.nodeAttrs().add(Style.FILLED)

    val nodes =
        vertices.associateWith { v ->
            val color = colors[v] ?: defaultColor
            mutNode(v)
                .add(Label.of(labels[v] ?: v))
                .add(Color.rgb(color.r, color.g, color.b).fill())
                .add(if (color.isDark()) Color.WHITE.font() else Color.BLACK.font())
        }
    nodes.values.forEach(graph::add)

    val edges =
        adjacency.flatMap { (from, tos) -> tos.map { from to it } }
            .distinctBy { (a, b) -> if (directed || a <= b) a to b else b to a }
    for ((from, to) in edges) nodes.getValue(from).addLink(nodes.getValue(to))

    val file = outputFile(name)
    Graphviz.fromGraph(graph).render(Format.PNG).toFile(file)
    logSaved(file)
    return file
}

private fun Day.outputFile(name: String): File =
    File("./output/${canonicalIndex()}/${INPUT_KIND.name}$INPUT_ID-$name.png").also {
        it.parentFile.mkdirs()
    }

private fun logSaved(file: File) {
    log("Image saved", file.canonicalFile.toPath().toUri().toString(), full = true)
}
