/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package movement;

import core.Coord;
import core.ParetoRNG;
import core.Settings;

/**
 * Random Walk movement model
 * 
 * @author Frans Ekman
 */
public class LevyWalk2 extends MovementModel implements SwitchableMovement {

	private Coord lastWaypoint;
	private double minDistance;
	private double maxDistance;
	
	private ParetoRNG distanceGenerator;

	public LevyWalk2(Settings settings) {
		super(settings);
		this.maxDistance = Double.POSITIVE_INFINITY;
		// this.maxDistance = 100.0;
		minDistance = 0.5;
		double alpha = 0.3;
		distanceGenerator = new ParetoRNG(this.rng, alpha, minDistance, maxDistance);
	}

	private LevyWalk2(LevyWalk2 rwp) {
		super(rwp);
		minDistance = rwp.minDistance;
		maxDistance = rwp.maxDistance;
		this.distanceGenerator = new ParetoRNG(this.rng, 0.3, minDistance, maxDistance);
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
		while (true) {
			
			double angle = rng.nextDouble() * 2 * Math.PI; //menghasilkan sudut acak dalam radian
			double distance = distanceGenerator.getDouble();
	
			double x = lastWaypoint.getX() + distance * Math.cos(angle); 
			double y = lastWaypoint.getY() + distance * Math.sin(angle);
		
			x = Math.max(0, Math.min(x, maxX));
			y = Math.max(0, Math.min(y, maxY));

			c = new Coord(x,y);
			
			if (x > 0 && y > 0 && x < maxX && y < maxY) {
				break;
			}
		}
		
		p.addWaypoint(c); //menambahkan koordinat baru (c) ke dalam path
		
		this.lastWaypoint = c; 
		return p; 
	}

	// private double sampleRestTime(){
	// 	double u = rng.nextDouble();
	// 	return Math.log(u) * meanRestTime;
	// }
	
	@Override
	public LevyWalk2 replicate() {
		return new LevyWalk2(this);
	}

	@Override
	public boolean wantDrawTail(){
		return true;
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
