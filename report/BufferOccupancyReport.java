/*
 * @(#)CommunityDetectionReport.java
 *
 * Copyright 2010 by University of Pittsburgh, released under GPLv3.
 * 
 */
package report;

import core.*;
import java.util.*;
// import routing.*;
// import routing.community.CommunityDetectionEngine;

public class BufferOccupancyReport extends Report implements UpdateListener
{
	public static final String BUFFER_REPORT_INTERVAL = "occupancyInterval";
	public static final int DEFAULT_BUFFER_REPORT_INTERVAL = 3600;

	private double lastRecord = Double.MIN_VALUE;
	private int interval;

	private Map<DTNHost, Double> bufferCounts = new HashMap<>();
	private int updateCounter = 0;

	public BufferOccupancyReport()
	{
		super();

		Settings settings = getSettings();
		if (settings.contains(BUFFER_REPORT_INTERVAL)) {
			interval = settings.getInt(BUFFER_REPORT_INTERVAL);
		} else {
			interval = -1;
		}

		if (interval < 0) {
			interval = DEFAULT_BUFFER_REPORT_INTERVAL;
		}
	}

	
	@Override
	public void updated(List<DTNHost> hosts) {
		if (isWarmup()) {
			return;
		}

		if (SimClock.getTime() - lastRecord >= interval) {
			lastRecord = SimClock.getTime();
			printLine(hosts);
			updateCounter++;
		}
	}

	private void printLine(List<DTNHost> hosts){
		double bufferOccupancy = 0.0; //total persentase penggunaan buffer sermua host
		double bo2 = 0.0; //menyimpan jumlah kuadrat persentase penggunaan buffer (digunakan untuk menghitung varians)

		for (DTNHost h : hosts) { //loop melalui setiap hosts
			double tmp = h.getBufferOccupancy(); // mendapatkan nilai buffer occupancy dari host saat ini
			/* Memastikan nilai tidak melebihi 100% menggunakan operator ternary
			 *  jika tmp <= 100.0, gunakan nilai aslinya, jika > 100.0, gunakan 100
			 */
			tmp = (tmp<=100.0)?(tmp):(100.0); 
			bufferOccupancy += tmp; 
			/*Menghitung komponen untuk varians
			 * mengkuadratkan nilai tmp dan membagi dengan 100, hasilnya di tambahkan ke dalam bo2
			 */
			bo2 += (tmp*tmp)/100.0;
		}

		double E_X = bufferOccupancy / hosts.size(); //menghitung rata" (expected value) penggunaan buffer : total BuffOcc : host
		double Var_X = bo2 / hosts.size() - (E_X*E_X)/100.0; // menghitung varians penggunaan buffer

		String output = format(SimClock.getTime()) + " " + format(E_X) + " " + format(Var_X);
		write(output);
	}

	@Override
	public void done()
	{
		for (Map.Entry<DTNHost, Double> entry : bufferCounts.entrySet()) {
			DTNHost a = entry.getKey();
			Integer b = a.getAddress();
			Double avgBuffer = entry.getValue()/updateCounter;
			write(""+ b + ' ' + avgBuffer);
		}
		
		super.done();
	}
	
}
