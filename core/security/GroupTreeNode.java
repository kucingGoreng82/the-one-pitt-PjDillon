/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package core.security;

import core.DTNHost;
import java.math.BigInteger;


public class GroupTreeNode {
	
	public DTNHost host;
	public DhNode dh;

	public GroupTreeNode parent;
	public GroupTreeNode left;
	public GroupTreeNode right;

	// public BigInteger publicKey;
	// public BigInteger privateKey;
	public BigInteger groupKey;

	public boolean isLeaf() {
		return left == null && right == null;
	}
}