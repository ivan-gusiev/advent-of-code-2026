import java.awt.Image
import java.awt.image.BufferedImage

val SIMPLE_PALETTE = mapOf('#' to Int.MAX_VALUE, '.' to 0)

fun <T> drawGrid(grid: Grid<T>, palette: (T) -> Int): Image {
    val img = BufferedImage(grid.width, grid.height, BufferedImage.TYPE_INT_RGB)
    grid.points().forEach {
        val value = grid[it]
        val color = palette(value)
        img.setRGB(it.x, it.y, color)
    }
    throw Exception("ahh")
}
