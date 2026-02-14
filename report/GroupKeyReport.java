/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package report;

import core.ConnectionListener;
import core.DTNHost;
import core.security.GroupKeyTree;
import core.security.TreeGui;

/**
 * Link connectivity report generator for ONE StandardEventsReader input.
 * Connections that start during the warm up period are ignored.
 */
public class GroupKeyReport extends Report implements ConnectionListener{
	private GroupKeyTree tree = new GroupKeyTree();
	private EncounterTreeReport encounter = new EncounterTreeReport();
	private boolean initial = false;

    @Override
    public void hostsConnected(DTNHost a, DTNHost b) {
        if(!initial) { //pertemuan pertama
			tree.joinNode(a);
			TreeGui.init(tree);
			encounter.recordEncounter(a, b);
			initial = true;
			write("Root dibuat : "+ a);
			return;
		}

		if (!tree.contains(a)) {
			tree.joinNode(a);
			// TreeGui.refresh();
			write(a + " join ke grup melalui " + b);
		}
		
		if(!encounter.hasNode(b)){
			tree.joinNode(b);
			// TreeGui.refresh();
			write(b + " join ke grup melalui " + a);
		}

		encounter.recordEncounter(a, b);
		TreeGui.refresh();
    }

    @Override
    public void hostsDisconnected(DTNHost host1, DTNHost host2) {}

	public void done(){
		TreeGui.refresh();
		write("Final Group Key: " + tree.getRoot().groupKey);
	}
}
