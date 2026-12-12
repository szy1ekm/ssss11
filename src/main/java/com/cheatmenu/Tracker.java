package com.cheatmenu;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sledzenie graczy: tracery (linie od celownika do graczy) i lista na ekranie.
 * <p>
 * Tracery sa rysowane w warstwie HUD: pozycje graczy sa rzutowane na ekran na podstawie
 * pozycji, kata kamery i FOV. Dzieki temu nie potrzeba mixinow ani wlasnego pipeline'u
 * renderowania, a linie sa widoczne przez sciany.
 */
public final class Tracker {
	public static boolean tracers = true;
	public static boolean list = true;
	public static boolean coords = false;
	/** Maksymalny dystans sledzenia w blokach. */
	public static int range = 128;

	private static final String[] COMPASS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
	private static final int MAX_LIST_ENTRIES = 10;
	private static final int MAX_TRACERS = 24;
	private static final int EDGE_MARGIN = 12;

	private Tracker() {
	}

	public static void disableAll() {
		tracers = false;
		list = false;
		coords = false;
	}

	/** Gracze w zasiegu, od najblizszego. */
	private static List<Player> targets(Minecraft mc) {
		List<Player> result = new ArrayList<>();
		if (mc.level == null || mc.player == null) {
			return result;
		}
		for (Player player : mc.level.players()) {
			if (player == mc.player || player.isSpectator()) {
				continue;
			}
			if (player.distanceTo(mc.player) > range) {
				continue;
			}
			result.add(player);
		}
		result.sort(Comparator.comparingDouble((Player p) -> p.distanceToSqr(mc.player)));
		return result;
	}

	private static int colorFor(double distance) {
		if (distance < 20) {
			return 0xFFFF3030; // blisko - czerwony
		}
		if (distance < 50) {
			return 0xFFFFD030; // srednio - zolty
		}
		return 0xFF30FF30; // daleko - zielony
	}

	/** Wywolywane przez HUD co klatke. */
	public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) {
			return;
		}
		Font font = mc.font;
		List<Player> targets = targets(mc);

		if (tracers) {
			drawTracers(graphics, mc, font, targets);
		}
		drawList(graphics, mc, font, targets);
	}

	// ----------------------------------------------------------------- TRACERY

	private static void drawTracers(GuiGraphicsExtractor graphics, Minecraft mc, Font font, List<Player> targets) {
		int width = mc.getWindow().getGuiScaledWidth();
		int height = mc.getWindow().getGuiScaledHeight();
		double cx = width / 2.0;
		double cy = height / 2.0;

		// Baza kamery z kata patrzenia gracza (yaw 0 = poludnie, +Z)
		double yaw = Math.toRadians(mc.player.getYRot());
		double pitch = Math.toRadians(mc.player.getXRot());
		double sinYaw = Math.sin(yaw);
		double cosYaw = Math.cos(yaw);
		double sinPitch = Math.sin(pitch);
		double cosPitch = Math.cos(pitch);

		double fx = -sinYaw * cosPitch;
		double fy = -sinPitch;
		double fz = cosYaw * cosPitch;
		double rx = -cosYaw;
		double rz = -sinYaw;
		double ux = -sinYaw * sinPitch;
		double uy = cosPitch;
		double uz = cosYaw * sinPitch;

		double tanHalfFov = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
		double aspect = (double) width / (double) height;

		double eyeX = mc.player.getX();
		double eyeY = mc.player.getEyeY();
		double eyeZ = mc.player.getZ();

		int count = 0;
		for (Player player : targets) {
			if (count++ >= MAX_TRACERS) {
				break;
			}

			double dx = player.getX() - eyeX;
			double dy = player.getY() + player.getBbHeight() / 2.0 - eyeY;
			double dz = player.getZ() - eyeZ;

			double forward = dx * fx + dy * fy + dz * fz;
			double right = dx * rx + dz * rz;
			double up = dx * ux + dy * uy + dz * uz;

			boolean inFront = forward > 0.1;
			double sx;
			double sy;
			if (inFront) {
				sx = cx + (right / (forward * tanHalfFov * aspect)) * cx;
				sy = cy - (up / (forward * tanHalfFov)) * cy;
			} else {
				// Gracz za plecami: kierunek w bok/gora, docisniety do krawedzi ekranu
				double len = Math.hypot(right, up);
				if (len < 1.0E-6) {
					right = 0;
					up = -1;
					len = 1;
				}
				sx = cx + right / len * 10000.0;
				sy = cy - up / len * 10000.0;
			}

			boolean onScreen = inFront
					&& sx >= EDGE_MARGIN && sx <= width - EDGE_MARGIN
					&& sy >= EDGE_MARGIN && sy <= height - EDGE_MARGIN;

			if (!onScreen) {
				double vx = sx - cx;
				double vy = sy - cy;
				double tx = (cx - EDGE_MARGIN) / Math.max(Math.abs(vx), 1.0E-6);
				double ty = (cy - EDGE_MARGIN) / Math.max(Math.abs(vy), 1.0E-6);
				double t = Math.min(tx, ty);
				if (t < 1.0) {
					sx = cx + vx * t;
					sy = cy + vy * t;
				}
			}

			double distance = player.distanceTo(mc.player);
			int color = colorFor(distance);

			drawLine(graphics, cx, cy, sx, sy, color);

			// Ramka wokol gracza i podpis, gdy jest na ekranie
			if (onScreen) {
				int bx = (int) Math.round(sx);
				int by = (int) Math.round(sy);
				drawBox(graphics, bx - 5, by - 5, bx + 5, by + 5, color);

				String label = player.getName().getString() + " " + (int) distance + "m";
				graphics.text(font, label, bx - font.width(label) / 2, by - 18, color, true);
			}
		}
	}

	/** Linia z pelnych kwadracikow 2x2, zaczynajaca sie kawalek od celownika. */
	private static void drawLine(GuiGraphicsExtractor graphics, double x0, double y0, double x1, double y1, int color) {
		double dx = x1 - x0;
		double dy = y1 - y0;
		double length = Math.hypot(dx, dy);
		if (length < 20) {
			return;
		}
		double startOffset = 12.0;
		double sx = x0 + dx / length * startOffset;
		double sy = y0 + dy / length * startOffset;
		double remaining = length - startOffset;
		int steps = (int) Math.ceil(remaining / 2.0);
		for (int i = 0; i <= steps; i++) {
			double t = (double) i / Math.max(steps, 1);
			int x = (int) Math.round(sx + (x1 - sx) * t);
			int y = (int) Math.round(sy + (y1 - sy) * t);
			graphics.fill(x, y, x + 2, y + 2, color);
		}
	}

	private static void drawBox(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color) {
		graphics.fill(x1, y1, x2, y1 + 1, color); // gora
		graphics.fill(x1, y2 - 1, x2, y2, color); // dol
		graphics.fill(x1, y1, x1 + 1, y2, color); // lewo
		graphics.fill(x2 - 1, y1, x2, y2, color); // prawo
	}

	// ------------------------------------------------------------------- LISTA

	private static void drawList(GuiGraphicsExtractor graphics, Minecraft mc, Font font, List<Player> targets) {
		int y = 4;
		graphics.text(font, "Tracker [P]", 4, y, 0xFFFFFFFF, true);
		y += 10;

		if (!list) {
			return;
		}

		if (targets.isEmpty()) {
			graphics.text(font, "Brak graczy w zasięgu", 4, y, 0xFFAAAAAA, true);
			return;
		}

		int shown = 0;
		for (Player player : targets) {
			if (shown >= MAX_LIST_ENTRIES) {
				graphics.text(font, "... i " + (targets.size() - shown) + " więcej", 4, y, 0xFFAAAAAA, true);
				break;
			}

			double distance = player.distanceTo(mc.player);
			double dx = player.getX() - mc.player.getX();
			double dz = player.getZ() - mc.player.getZ();
			double angle = Math.toDegrees(Math.atan2(dx, -dz)); // 0 = polnoc, 90 = wschod
			String direction = COMPASS[(int) Math.round(angle / 45.0) & 7];

			StringBuilder line = new StringBuilder();
			line.append(player.getName().getString())
					.append("  ").append((int) distance).append("m ")
					.append(direction);
			if (coords) {
				line.append("  [")
						.append(player.getBlockX()).append(' ')
						.append(player.getBlockY()).append(' ')
						.append(player.getBlockZ()).append(']');
			}

			graphics.text(font, line.toString(), 4, y, colorFor(distance), true);
			y += 10;
			shown++;
		}
	}
}
