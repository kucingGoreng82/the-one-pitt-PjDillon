/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package routing;

import core.Connection;
import core.DTNHost;
import core.Message;
import core.Settings;

/**
 * Epidemic message router with drop-oldest buffer and only single transferring
 * connections at a time.
 */
public class EpidemicRouterDecision implements RoutingDecisionEngine {
	
	/**
	 * Constructor. Creates a new message router based on the settings in
	 * the given Settings object.
	 * @param s The settings object
	 */
	public EpidemicRouterDecision(Settings s) {
		super(s);
		//TODO: read&use epidemic router specific settings (if any)
	}
	
	/**
	 * Copy constructor.
	 * @param r The router prototype where setting values are copied from
	 */
	protected EpidemicRouterDecision(EpidemicRouterDecision r) {
		super(r);
		//TODO: copy epidemic settings here (if any)
	}
			
	@Override
	public void update() {
		super.update();
		if (isTransferring() || !canStartTransfer()) {
			return; // transferring, don't try other connections yet
		}
		
		// Try first the messages that can be delivered to final recipient
		if (exchangeDeliverableMessages() != null) {
			return; // started a transfer, don't try others (yet)
		}
		
		// then try any/all message to any/all connection
		this.tryAllMessagesToAllConnections();
	}
	
	
	@Override
	public EpidemicRouterDecision replicate() {
		return new EpidemicRouterDecision(this);
	}

	@Override
	public void connectionUp(DTNHost thisHost, DTNHost peer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'connectionUp'");
	}

	@Override
	public void connectionDown(DTNHost thisHost, DTNHost peer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'connectionDown'");
	}

	@Override
	public void doExchangeForNewConnection(Connection con, DTNHost peer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'doExchangeForNewConnection'");
	}

	@Override
	public boolean newMessage(Message m) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'newMessage'");
	}

	@Override
	public boolean isFinalDest(Message m, DTNHost aHost) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'isFinalDest'");
	}

	@Override
	public boolean shouldSaveReceivedMessage(Message m, DTNHost thisHost) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'shouldSaveReceivedMessage'");
	}

	@Override
	public boolean shouldSendMessageToHost(Message m, DTNHost otherHost) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'shouldSendMessageToHost'");
	}

	@Override
	public boolean shouldDeleteSentMessage(Message m, DTNHost otherHost) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'shouldDeleteSentMessage'");
	}

	@Override
	public boolean shouldDeleteOldMessage(Message m, DTNHost hostReportingOld) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'shouldDeleteOldMessage'");
	}

}