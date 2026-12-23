package decorativeaxolotlblocks.client;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Makes the flat gills, tails and fins of axolotl models show their picture from both sides when drawn
 * with back faces culled.
 *
 * <p>A flat (zero-thickness) box has a face on each side in the same plane. On the axolotl textures
 * the gills, the tail and the back fin have their picture on one face only (the north or west one,
 * the first in the texture) and are clear on the other. Vanilla draws axolotls without culling, so the
 * picture shows from both sides. Our models are culled, so the flat legs (which have a picture on both
 * faces) do not flicker; this puts the picture on the clear face too, mirrored, as vanilla shows it.
 * Legs (parts named {@code *_leg}) and flat boxes lying level are left as they are.
 */
public final class FlatFaces {
	private FlatFaces() {
	}

	public static <T extends Model<?>> T showFrontFromBehind(T model) {
		showFrontFromBehind(model.root());
		return model;
	}

	public static ModelPart showFrontFromBehind(ModelPart root) {
		root.visit(new PoseStack(), (pose, path, index, cube) -> {
			if (path.endsWith("_leg")) {
				return;
			}
			float dx = Math.abs(cube.maxX - cube.minX);
			float dy = Math.abs(cube.maxY - cube.minY);
			float dz = Math.abs(cube.maxZ - cube.minZ);
			if (dy == 0.0F) {
				return;
			}
			if (dx == 0.0F) {
				copyFront(cube, 0);
			} else if (dz == 0.0F) {
				copyFront(cube, 2);
			}
		});
		return root;
	}

	/** Replaces the clear one of the two faces across the given axis with the other one, turned round. */
	private static void copyFront(ModelPart.Cube cube, int axis) {
		int front = -1;
		int back = -1;
		for (int i = 0; i < cube.polygons.length; i++) {
			if (Math.abs(cube.polygons[i].normal().get(axis)) < 0.5F) {
				continue;
			}
			if (front < 0) {
				front = i;
			} else {
				back = i;
			}
		}
		if (front < 0 || back < 0) {
			return;
		}
		// The face with the picture comes first in the texture.
		if (minU(cube.polygons[back]) < minU(cube.polygons[front])) {
			int tmp = front;
			front = back;
			back = tmp;
		}
		ModelPart.Polygon picture = cube.polygons[front];
		ModelPart.Vertex[] vertices = new ModelPart.Vertex[picture.vertices().length];
		for (int i = 0; i < vertices.length; i++) {
			vertices[i] = picture.vertices()[vertices.length - 1 - i];
		}
		cube.polygons[back] = new ModelPart.Polygon(vertices, new Vector3f(picture.normal()).negate());
	}

	private static float minU(ModelPart.Polygon polygon) {
		float min = Float.MAX_VALUE;
		for (ModelPart.Vertex vertex : polygon.vertices()) {
			min = Math.min(min, vertex.u());
		}
		return min;
	}
}
