/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import core.DTNHost;
import core.Message;
import core.MessageListener;
import core.SimClock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OverheadPerInterval extends Report implements MessageListener {
	private Map<DTNHost, Map<Integer, Integer>> deliversPerNode;
	private Map<DTNHost, Map<Integer,Integer>> forwardPerNode;

	private int intervalDuration;
	private int maxInterval;

	
	public OverheadPerInterval() {
		init();
	}

	@Override
	protected void init() {
		super.init();
		this.deliversPerNode = new HashMap<>();
		this.forwardPerNode = new HashMap<>();

		this.intervalDuration = 300;
		this.maxInterval = 0;
	}

	
	public void messageDeleted(Message m, DTNHost where, boolean dropped) {}

	
	public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {}

	
	public void messageTransferred(Message m, DTNHost from, DTNHost to,
			boolean finalTarget) {
		if (isWarmupID(m.getId())) {
			return;
		}

		int currentInterval = (int)(SimClock.getTime() / intervalDuration);
		maxInterval = Math.max(maxInterval, currentInterval);

		if (!to.equals(m.getTo())) {
			forwardPerNode.computeIfAbsent(from, k -> new HashMap<>()).merge(currentInterval, 1, Integer::sum);
		}

		if(to.equals(m.getTo())){
			deliversPerNode.computeIfAbsent(to, k -> new HashMap<>()).merge(currentInterval, 1, Integer::sum);
		}
	}


	public void newMessage(Message m) {}
	
	
	public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}
	

	@Override
	public void done() {
		//header
		write("Overhead Ratio per Node per Interval");
		write("Interval duration" + intervalDuration + " seconds");
		write("-----------------------------------------------");

		StringBuilder header = new StringBuilder("Node\t");
		for (int i = 0; i <= maxInterval; i++) {
        header.append(String.format("%d-%d\t", 
            i * intervalDuration, (i + 1) * intervalDuration));
    	}
    	write(header.toString());

		//data
		List<DTNHost> nodes = new ArrayList<>(forwardPerNode.keySet());
		nodes.sort(Comparator.comparingInt(DTNHost :: getAddress));

		for(DTNHost node : nodes){
			StringBuilder line = new StringBuilder(node.getAddress() + "\t");
			Map<Integer, Integer> forward = forwardPerNode.get(node);
			Map<Integer, Integer> delivery = deliversPerNode.getOrDefault(node, new HashMap<>());

			for (int i = 0; i <= maxInterval; i++){
				int fwd = forward.getOrDefault(i, 0);
				int del = delivery.getOrDefault(i, 0);
				double overhead = (del == 0) ? Double.NaN : (double)(fwd - del) / del;

				line.append(String.format("%.2f", overhead)).append("\t");
			}
			write(line.toString());
		}

		super.done();
	}
}