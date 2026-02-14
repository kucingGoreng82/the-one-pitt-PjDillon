/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import core.DTNHost;
import java.util.*;

/**
 * The total- vs. the unique encounters for each node
 * 
 * @author Frans Ekman
 */
public class EncounterTreeReport extends Report {

	private Map<DTNHost, Set<DTNHost>> tree = new HashMap<>();
	
	public boolean hasNode(DTNHost h) {
		return tree.containsKey(h);
	}

	public void addNode(DTNHost h){
		tree.put(h, new HashSet<>());
	}

	public void addEdge(DTNHost a, DTNHost b){
		tree.get(a).add(b);
	}

	public void recordEncounter(DTNHost a, DTNHost b){
		if(!hasNode(a)) addNode(a);
		if(!hasNode(b)) addNode(b);

		addEdge(a, b);
	}
}
