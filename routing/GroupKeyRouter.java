package routing;

import core.*;
import core.security.GroupKeyTree;
/**
 * Class for storing routing related information in a tree form for
 * user interface(s). 
 */
public class GroupKeyRouter extends ActiveRouter {

	private static GroupKeyTree tree = new GroupKeyTree();
	private boolean joined = false;

	public GroupKeyRouter(Settings s) {
		super(s);
	}

	protected GroupKeyRouter(GroupKeyRouter r) {
		super(r);
		this.joined = r.joined;
	}

	@Override
	public MessageRouter replicate() {
		return new GroupKeyRouter(this);
	}
	
	@Override
	public void changedConnection(Connection con) {
		DTNHost me = getHost();
		DTNHost other = con.getOtherNode(me);

		if (con.isUp()) {
			if(!joined){
				tree.joinNode(me);
				joined = true;
			}

			if (!tree.contains(other)) {
				tree.joinNode(other);
			}
		}

		if (!con.isUp()) {
			tree.leaveNode(other);
		}
	}	
}
