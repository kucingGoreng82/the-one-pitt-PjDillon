/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import core.DTNHost;
import core.Message;
import core.MessageListener;
import core.SimClock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Report for generating different kind of total statistics about message
 * relaying performance. Messages that were created during the warm up period
 * are ignored.
 * <P><strong>Note:</strong> if some statistics could not be created (e.g.
 * overhead ratio if no messages were delivered) "NaN" is reported for
 * double values and zero for integer median(s).
 */
public class DropPerNode_2 extends Report implements MessageListener {
	private Map<DTNHost, List<Integer>> dropCountByNodePerInterval;
	private Map<DTNHost, Integer> dropCountPerNode;

	private int interval;	
	private double lastRecord = Double.MIN_VALUE;
	/**
	 * Constructor.
	 */
	public DropPerNode_2() {
		init();
	}

	@Override
	protected void init() {
		super.init();
		this.dropCountPerNode = new HashMap<DTNHost, Integer>();
		this.dropCountByNodePerInterval = new HashMap<>();
		this.interval = 300;// 5 menit
	}

	
	public void messageDeleted(Message m, DTNHost where, boolean dropped) {
		if (isWarmupID(m.getId())) {
			return;
		}
		
		if (dropped) {
			int currentDrops = dropCountPerNode.getOrDefault(where, 0);
			dropCountPerNode.put(where, currentDrops + 1);
		}

		if(SimClock.getTime() - lastRecord >= interval){
			lastRecord = SimClock.getTime();
		}
	}

	
	public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {}

	
	public void messageTransferred(Message m, DTNHost from, DTNHost to,
			boolean finalTarget) {}


	public void newMessage(Message m) {}
	
	
	public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}
	

	@Override
	public void done() {
		String stats = "";
		for (Map.Entry entry : this.dropCountByNodePerInterval.entrySet()){
			stats += entry.getKey();
			stats += entry.getValue();
		}
		super.done();
	}
	
}
