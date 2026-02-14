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
public class LevyWalk3 extends MovementModel implements SwitchableMovement {

	private Coord lastWaypoint;
	private double minDistance;
	private double maxDistance;
	
	private ParetoRNG distanceGenerator;

	private Coord startP;
	private Coord endP;
	private boolean hasDest = false;

	public LevyWalk3(Settings settings) {
		super(settings);
		this.maxDistance = Double.POSITIVE_INFINITY;
		minDistance = 0.5;
		double alpha = 0.3;
		distanceGenerator = new ParetoRNG(this.rng, alpha, minDistance, maxDistance);

		  if (settings.contains("startX") && settings.contains("startY") && 
            settings.contains("endX") && settings.contains("endY")) {
			double startX = settings.getDouble("startX");
			double startY = settings.getDouble("startY");
			double endX = settings.getDouble("endX");
			double endY = settings.getDouble("endY");

			this.startP = new Coord(startX, startY);
			this.endP = new Coord(endX, endY);
			this.lastWaypoint = startP;
			this.hasDest = true;
		}
	}

	private LevyWalk3(LevyWalk3 rwp) {
		super(rwp);
		minDistance = rwp.minDistance;
		maxDistance = rwp.maxDistance;
		this.distanceGenerator = new ParetoRNG(this.rng, 0.3, minDistance, maxDistance);
	}

	public void setLocation(Coord start, Coord end){
		this.startP = start;
		this.endP = end;
		this.lastWaypoint = start;
		this.hasDest = true;
	}
	
	/**
	 * Returns a possible (random) placement for a host
	 * @return Random position on the map
	 */
	@Override
	public Coord getInitialLocation() {
		if (hasDest) {
			this.lastWaypoint = startP;
			return startP;
		} else {
			assert rng != null : "MovementModel not initialized!";
			double x = rng.nextDouble() * getMaxX();
			double y = rng.nextDouble() * getMaxY();
			Coord c = new Coord(x,y);

			this.lastWaypoint = c;
			return c;
		}
	}
	
	// @Override
	// public Path getPath() {
	// 	if (hasDest && lastWaypoint.equals(endP)) {
	// 		return new Path(0);
	// 	}
	// 	Path p;
	// 	p = new Path(generateSpeed());
	// 	p.addWaypoint(lastWaypoint.clone());
	// 	double maxX = getMaxX();
	// 	double maxY = getMaxY();
		
	// 	Coord c = null;
	// 	while (true) {
			
	// 		double angle = rng.nextDouble() * 2 * Math.PI; //menghasilkan sudut acak dalam radian
	// 		double distance = distanceGenerator.getDouble();
	
	// 		double x = lastWaypoint.getX() + distance * Math.cos(angle); 
	// 		double y = lastWaypoint.getY() + distance * Math.sin(angle);
		
	// 		x = Math.max(0, Math.min(x, maxX));
	// 		y = Math.max(0, Math.min(y, maxY));

	// 		c = new Coord(x,y);
			
	// 		if (x > 0 && y > 0 && x < maxX && y < maxY) {
	// 			break;
	// 		}
	// 	}
		
	// 	p.addWaypoint(c); //menambahkan koordinat baru (c) ke dalam path
		
	// 	this.lastWaypoint = c; 
	// 	return p; 
	// }
	@Override
	public Path getPath() {
    	Path p = new Path(generateSpeed());
    	p.addWaypoint(lastWaypoint.clone());

    	if (hasDest && lastWaypoint.equals(endP)) {
        	return p; // Sudah sampai tujuan
    	}

    	double angle, distance;
    	double x, y;

    	if (hasDest) {
        	// Arahkan pergerakan ke tujuan (endP) dengan probabilitas tertentu
        	if (rng.nextDouble() < 0.7) { // 70% chance bergerak ke tujuan
            	angle = Math.atan2(endP.getY() - lastWaypoint.getY(), 
                              endP.getX() - lastWaypoint.getX());
            	distance = distanceGenerator.getDouble();
        	} else { // 30% chance gerak acak (Levy Walk)
            	angle = rng.nextDouble() * 2 * Math.PI;
            	distance = distanceGenerator.getDouble();
        	}
    	} else {
        	// Pure random movement jika tidak ada tujuan
        	angle = rng.nextDouble() * 2 * Math.PI;
        	distance = distanceGenerator.getDouble();
    	}

    	x = lastWaypoint.getX() + distance * Math.cos(angle);
    	y = lastWaypoint.getY() + distance * Math.sin(angle);

    	// Pastikan tidak keluar batas area
    	x = Math.max(0, Math.min(x, getMaxX()));
    	y = Math.max(0, Math.min(y, getMaxY()));

    	Coord nextWaypoint = new Coord(x, y);
    	p.addWaypoint(nextWaypoint);
    	lastWaypoint = nextWaypoint;

    	return p;
	}

	@Override
	public LevyWalk3 replicate() {
		return new LevyWalk3(this);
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
