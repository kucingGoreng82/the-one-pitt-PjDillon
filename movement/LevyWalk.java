/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package movement;

import core.Coord;
import core.Settings;

/**
 * Random Walk movement model
 * 
 * @author Frans Ekman
 */
public class LevyWalk extends MovementModel implements SwitchableMovement {

	private Coord lastWaypoint;
	private double minDistance;
	private double maxDistance;

	public LevyWalk(Settings settings) {
		super(settings);
		minDistance = 0;
		maxDistance = 50;
	}
	
	private LevyWalk(LevyWalk rwp) {
		super(rwp);
		minDistance = rwp.minDistance;
		maxDistance = rwp.maxDistance;
	}
	
	/**
	 * Returns a possible (random) placement for a host
	 * @return Random position on the map
	 */
	@Override
	public Coord getInitialLocation() {
		assert rng != null : "MovementModel not initialized!";
		double x = rng.nextDouble() * getMaxX();
		double y = rng.nextDouble() * getMaxY();
		Coord c = new Coord(x,y);

		this.lastWaypoint = c;
		return c;
	}
	
	@Override
	public Path getPath() {
		Path p;
		p = new Path(generateSpeed());
		p.addWaypoint(lastWaypoint.clone());
		double maxX = getMaxX();
		double maxY = getMaxY();
		
		Coord c = null;
		double distance;
		while (true) {
			
			double angle = rng.nextDouble() * 2 * Math.PI; //menghasilkan sudut acak dalam radian
			distance = pareto(0.3,200.0);
	
			double x = lastWaypoint.getX() + distance * Math.cos(angle); 
			double y = lastWaypoint.getY() + distance * Math.sin(angle);
		
			x = Math.max(0, (int) Math.min(x, maxX));
			y = Math.max(0, Math.min(y, maxY));

			c = new Coord(x,y);
			
			if (x > 0 && y > 0 && x < maxX && y < maxY) {
				break;
			}
		}

		double speed = p.getSpeed();
		double duration = distance / speed;
		
		p.addWaypoint(c, duration); //menambahkan koordinat baru (c) ke dalam path
		
		this.lastWaypoint = c; 
		return p; 
	}

	private double pareto (double alpha, double scale){
		double u = rng.nextDouble();
		return scale / Math.pow(1 - u, 1.0 / alpha);
	}
	
	@Override
	public LevyWalk replicate() {
		return new LevyWalk(this);
	}

	public Coord getLastLocation() {
		return lastWaypoint;
	}

	public void setLocation(Coord lastWaypoint) {
		this.lastWaypoint = lastWaypoint;
	}

	public boolean isReady() {
		return true;
	}
}
