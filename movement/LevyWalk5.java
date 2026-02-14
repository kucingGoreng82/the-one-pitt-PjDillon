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
public class LevyWalk5 extends MovementModel implements SwitchableMovement {

	private Coord lastWaypoint;
	private double minDistance;
	private double maxDistance;
	
	private ParetoRNG distanceGenerator;
	// private List<Double> segmentDurations;

	// private boolean isResting = false;
	// private double restTimeLeft = 0.0;
	// private double meanRestTime = 20.0;

	// private double restProb = 0.05;
	// private double updateInterval = 0.1;

	public LevyWalk5(Settings settings) {
		super(settings);
		this.maxDistance = Double.POSITIVE_INFINITY;
		// this.maxDistance = 100.0;
		minDistance = 0.5;
		double alpha = 0.3;
		distanceGenerator = new ParetoRNG(this.rng, alpha, minDistance, maxDistance);
		// this.segmentDurations = new ArrayList<>();
	}

	private LevyWalk5(LevyWalk5 rwp) {
		super(rwp);
		minDistance = rwp.minDistance;
		maxDistance = rwp.maxDistance;
		this.distanceGenerator = new ParetoRNG(this.rng, 0.3, minDistance, maxDistance);
		// this.segmentDurations = rwp.segmentDurations;
		// this.meanRestTime = rwp.meanRestTime;
		// this.restProb = rwp.restProb;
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
	
	// @Override
	// public Path getPath() {
    // 	Coord current = lastWaypoint.clone();
    // 	double maxX = getMaxX();
    // 	double maxY = getMaxY();

    // 	while (true) {
    //     	double angle = rng.nextDouble() * 2 * Math.PI;
    //     	double distance = distanceGenerator.getDouble(); 

    //     	double x = current.getX() + distance * Math.cos(angle);
    //     	double y = current.getY() + distance * Math.sin(angle);

    //     	x = Math.max(0, Math.min(x, maxX));
    //     	y = Math.max(0, Math.min(y, maxY));

    //     	Coord next = new Coord(x, y);

    //     	// validasi agar waypoint berada dalam area
    //     	if (x > 0 && y > 0 && x < maxX && y < maxY) {
    //         	double speed = generateSpeed();
    //         	double duration = distance / speed;

    //         	Path path = new Path(speed); 
    //         	path.addWaypoint(current);
    //         	path.addWaypoint(next, duration);

    //         	lastWaypoint = next;
    //         	return path;
    //     	}
    // 	}
	// }
	@Override
	public Path getPath(){
		Coord current = lastWaypoint.clone();
		double maxX = getMaxX();
		double maxY = getMaxY();

		while (true) {
			double angle = rng.nextDouble() * 2 * Math.PI;
			double distance = distanceGenerator.getDouble();

			double x = current.getX() + distance * Math.cos(angle);
        	double y = current.getY() + distance * Math.sin(angle);

        	x = Math.max(0, Math.min(x, maxX));
        	y = Math.max(0, Math.min(y, maxY));

			if (x > 0 && y > 0 && x < maxX && y < maxY) {
				Coord next = new Coord(x, y);

				double speed = calDuration();
				double duration = distance / speed;

				Path p = new Path(speed);
				p.addWaypoint(current);
				p.addWaypoint(next,duration);

				// segmentDurations.add(duration);
				lastWaypoint = next;
				return p;
			}
		}
	}

	private double calDuration(){
		return 0.5 + rng.nextDouble();
	}
	
	// private double sampleRestTime(){
	// 	double u = rng.nextDouble();
	// 	return Math.log(u) * meanRestTime;
	// }
	
	@Override
	public LevyWalk5 replicate() {
		return new LevyWalk5(this);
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
