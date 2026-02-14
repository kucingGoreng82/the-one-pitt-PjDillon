/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package core.security;

// import java.math.BigInteger;
import gui.GroupKeyFrame;
// import java.security.SecureRandom;


public class TreeGui {
	
	private static GroupKeyFrame frame;

	public static void init(GroupKeyTree tree){
		if (frame == null) {
			frame = new GroupKeyFrame(tree);
		}
	}

	public static void refresh(){
		if (frame != null) {
			frame.refresh();
		}
	}
}
