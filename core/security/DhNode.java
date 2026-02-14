
package core.security;

import java.math.BigInteger;
import java.security.SecureRandom;


public class DhNode {
	
	private static final SecureRandom rnd = new SecureRandom();

	private BigInteger p;
	private BigInteger g;
	private BigInteger priv;
	private BigInteger pub;
	
	public DhNode(BigInteger p, BigInteger g){
		this.p = p;
		this.g = g;
		this.priv = new BigInteger(128, rnd);
		this.pub = g.modPow(priv, p);
	}

	public BigInteger getPublicKey(){
		return pub;
	}

	public BigInteger getPrivateKey() {
		return priv;
	}

	public BigInteger computeShareKey(BigInteger otherPublic){
		return otherPublic.modPow(priv, p);
	}
	
}
