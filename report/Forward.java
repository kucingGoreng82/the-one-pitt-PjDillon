/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import core.DTNHost;
import core.Message;
import core.MessageListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Forward extends Report implements MessageListener {
	private Map<DTNHost, Integer> forwardPerNode;

	public Forward() {
		init();
	}

	@Override
	protected void init() {
		super.init();
		this.forwardPerNode = new HashMap<>();
	}

	
	public void messageDeleted(Message m, DTNHost where, boolean dropped) {}

	
	public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {
		if (isWarmupID(m.getId())) {
			return;
		}

		List<DTNHost> hops = m.getHops();
		boolean isFinalDelivery = hops.size() > 0 && to == m.getTo();

		if(!isFinalDelivery){
			int count = forwardPerNode.getOrDefault(from, 0);
			forwardPerNode.put(from, count + 1);
		}
	}

	
	public void messageTransferred(Message m, DTNHost from, DTNHost to,
			boolean finalTarget) {}


	public void newMessage(Message m) {}
	
	
	public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}
	

	@Override
	public void done() {
		write("Message forward per node for scenario" + getScenarioName());
		write("Simulation Time : " + format(getSimTime()));
		write("----------------------------------------------");
		
		forwardPerNode.forEach((node, count) ->
			write("Node " + node.getAddress() + ": " + count + " forwards")
		);

		int total = forwardPerNode.values().stream().mapToInt(Integer::intValue).sum();
		write("Total drops : " + total);
		super.done();
	}
	
}
