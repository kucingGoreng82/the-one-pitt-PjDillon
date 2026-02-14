/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package gui.playfield;

import core.Coord;
import core.DTNHost;
import core.Settings;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Visualization of a Path
 *
 */
public class NodeTrails extends PlayFieldGraphic {
	// private final static Color PATH_COLOR = Color.RED;
	private final Color trailColor;
    private final int trailWidth;
    private final List<Coord> trails;
    private final DTNHost host;

    public NodeTrails(DTNHost host) {
        Settings settings = new Settings("NodeTrails");
        
        this.trailColor = Color.BLACK;
        this.trailWidth = 1;
        this.host = host;
        this.trails = new ArrayList<>();
    }
    

	public void updateTrail (){
		Coord current = host.getLocation().clone();

		if (trails.isEmpty() || !trails.get(trails.size() - 1).equals(current)) {
			trails.add(current);
		}
	}
	
	/**
	 * Draws a line trough all path's coordinates.
	 * @param g2 The graphics context to draw to
	 */
	@Override
	public void draw(Graphics2D g2) {
		updateTrail();
		if (trails.size() < 2) return;
        
        g2.setColor(trailColor);
        g2.setStroke(new BasicStroke(trailWidth));
        
        Coord prev = trails.get(0);
        for (int i = 1; i < trails.size(); i++) {
            Coord next = trails.get(i);
            g2.drawLine(
                scale(prev.getX()), scale(prev.getY()),
                scale(next.getX()), scale(next.getY())
            );
            prev = next;
        }
	}

}
