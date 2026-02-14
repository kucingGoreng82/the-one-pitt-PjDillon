/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import core.DTNHost;
import core.Message;
import core.MessageListener;
import java.util.HashMap;
import java.util.Map;

public class Overhead extends Report implements MessageListener {
	private Map<DTNHost, Integer> receivedPerNode;
	private Map<DTNHost, Integer> forwardPerNode;

	
	public Overhead() {
		init();
	}

	@Override
	protected void init() {
		super.init();
		this.receivedPerNode = new HashMap<>();
		this.forwardPerNode = new HashMap<>();
	}

	
	public void messageDeleted(Message m, DTNHost where, boolean dropped) {}

	
	public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {
		if (isWarmupID(m.getId())) {
			return;
		}

		if(to == m.getTo()){
			receivedPerNode.merge(to, 1, Integer::sum);
		}

		if (from != m.getTo()){
			forwardPerNode.merge(from, 1, Integer::sum);
		}
	}

	
	public void messageTransferred(Message m, DTNHost from, DTNHost to,
			boolean finalTarget) {}


	public void newMessage(Message m) {}
	
	
	public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}
	

	@Override
	public void done() {
		int totalDelivered = 0; // Hitung total delivery

    	write("Overhead Analysis per Node");
    	write("-----------------------------------");

    	// Metrik 1: Forwarding vs Received
    	receivedPerNode.keySet().forEach(node -> {
        	int received = receivedPerNode.get(node);
        	int forwarded = forwardPerNode.getOrDefault(node, 0);
        	double overheadRelay = (received == 0) ? Double.NaN : (double) forwarded / received;

        	write(String.format("Node %-4d | Received: %-3d | Forwarded: %-3d | Relay Overhead: %-5.2f",
            	node.getAddress(), received, forwarded, overheadRelay));
    	});

    	// Metrik 2: Kontribusi overhead global
    	if (totalDelivered > 0) {
        	write("\nGlobal Overhead Contribution:");
        	forwardPerNode.forEach((node, forwarded) -> {
            	double contribution = (double) forwarded / totalDelivered;
            	write("Node " + node.getAddress() + ": " + format(contribution));
        	});
	}
		super.done();
	}
}