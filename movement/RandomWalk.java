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
public class RandomWalk extends MovementModel implements SwitchableMovement {

	private Coord lastWaypoint;
	private double minDistance;
	private double maxDistance;
	
	public RandomWalk(Settings settings) {
		super(settings);
		minDistance = 0;
		maxDistance = 50;
	}
	
	private RandomWalk(RandomWalk rwp) {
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
		while (true) {
			
			double angle = rng.nextDouble() * 2 * Math.PI; //menghasilkan sudut acak dalam radian
			double distance = minDistance + rng.nextDouble() * 
				(maxDistance - minDistance); //menghasilkan jarak acak antara minDistance dan MaxDistance
			
			/* menghitung koordinat baru menggunaakn trigonometri
			 * (cos untuk x, sin untuk y) 
			 * posisi baru = posisi terakhir + (distance x arah sudut angel)
			 */
			double x = lastWaypoint.getX() + distance * Math.cos(angle); 
			double y = lastWaypoint.getY() + distance * Math.sin(angle);
		
			c = new Coord(x,y);
			
			/* jika x dan y berada dalam area valid (0 < x < maxX, 0 < y < masY), keluar dari loop
			 * jika tidak, loop akan terus berjalan
			 */
			if (x > 0 && y > 0 && x < maxX && y < maxY) {
				break;
			}
		}
		
		p.addWaypoint(c); //menambahkan koordinat baru (c) ke dalam path
		
		this.lastWaypoint = c; //menyimpan koordinat terakhir untuk di gunakan dalam iterasi berikutnya
		/* mengembalikan object path yang berisi 
		 * 1. titik awal (lastWayPoint.clone())
		 * 2. Titik tujuan baru (c)
		 * 3. kecepatan gerak (generatedSepeed())
		 */
		return p; 
	}
	
	@Override
	public RandomWalk replicate() {
		return new RandomWalk(this);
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
