/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import core.DTNHost;
import core.Message;
import core.MessageListener;
import core.SimClock;

/**
 * Report for generating different kind of total statistics about message
 * relaying performance. Messages that were created during the warm up period
 * are ignored.
 * <P><strong>Note:</strong> if some statistics could not be created (e.g.
 * overhead ratio if no messages were delivered) "NaN" is reported for
 * double values and zero for integer median(s).
 */
public class DropPerNode extends Report implements MessageListener {
	// private Map<String, Double> creationTimes;
	private Map<DTNHost, Integer> dropCountPerNode;
	// private List<Double> latencies;
	// private List<Integer> hopCounts;
	// private List<Double> msgBufferTime;
	// private List<Double> rtt; // round trip times
	
	// private int nrofDropped;
	// private int nrofRemoved;
	// private int nrofStarted;
	// private int nrofAborted;
	// private int nrofRelayed;
	// private int nrofCreated;
	// private int nrofResponseReqCreated;
	// private int nrofResponseDelivered;
	// private int nrofDelivered;
	
	/**
	 * Constructor.
	 */
	public DropPerNode() {
		init();
	}

	@Override
	protected void init() {
		super.init();
		this.dropCountPerNode = new HashMap<DTNHost, Integer>();

		// this.creationTimes = new HashMap<String, Double>();
		// this.latencies = new ArrayList<Double>();
		// this.msgBufferTime = new ArrayList<Double>();
		// this.hopCounts = new ArrayList<Integer>();
		// this.rtt = new ArrayList<Double>();
		
		// this.nrofDropped = 0;
		// this.nrofRemoved = 0;
		// this.nrofStarted = 0;
		// this.nrofAborted = 0;
		// this.nrofRelayed = 0;
		// this.nrofCreated = 0;
		// this.nrofResponseReqCreated = 0;
		// this.nrofResponseDelivered = 0;
		// this.nrofDelivered = 0;
	}

	
	public void messageDeleted(Message m, DTNHost where, boolean dropped) {
		if (isWarmupID(m.getId())) {
			return;
		}
		
		if (dropped) {
			int currentDrops = dropCountPerNode.getOrDefault(where, 0);
			dropCountPerNode.put(where, currentDrops + 1);
		}
	}

	
	public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {}

	
	public void messageTransferred(Message m, DTNHost from, DTNHost to,
			boolean finalTarget) {}


	public void newMessage(Message m) {}
	
	
	public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}
	

	@Override
	public void done() {
		write("Drop Stats per node for scenario" + getScenarioName());
		write("Simulation Time : " + format(getSimTime()));
		write("----------------------------------------------");
		
		for (Map.Entry<DTNHost, Integer> entry : dropCountPerNode.entrySet()){
			DTNHost node = entry.getKey();
			int drops = entry.getValue();
			write("Node " + node.getAddress() + " : " + drops + " drops");
		}

		int totalDrops = dropCountPerNode.values().stream().mapToInt(Integer::intValue).sum();
		write("Total drops : " + totalDrops);
		super.done();
	}
	
}
