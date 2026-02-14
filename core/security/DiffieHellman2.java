/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package core.security;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public abstract class DiffieHellman2 {
	
	// private int number = 0;

	// public DiffieHellman(Settings s, int number) {
	// 	super();
	// 	this.number = number;
	// }
	
	// /**
	//  * Copy constructor.
	//  * @param r The router prototype where setting values are copied from
	//  */
	// protected DiffieHellman(DiffieHellman r) {
	// 	super();
	// 	this.number = r.number;
	// }

	private static boolean isPrime(BigInteger number) {
		// if (number == 2 || number == 3){
		// 	return true;
		// } else if(number %2 == 0 || number  < 2) {
		// 	return false;
		// }

		// for (int current = 3; current <= Math.sqrt(number); current += 2) {
		// 	if (number % current == 0) {
		// 		return false;
		// 	}
		// }
		// return true;
		return number.isProbablePrime(20);
	}

	private static int generatePrime(int minValue, int maxValue ){
		List<Integer> primes = new ArrayList<>();
		for (int i = minValue; i < maxValue; i++) {
			if(isPrime(i)){
				primes.add(i);
			}
		}

		if(primes.isEmpty()){
			throw new IllegalArgumentException("Bilangan Prima Tidak Ditemukan");
		}

		SecureRandom random = new SecureRandom();
		return primes.get(random.nextInt(primes.size()));
	}

	private static int generateRandom(int byteLenght){
		SecureRandom random = new SecureRandom();
		byte[] bytes = new byte[byteLenght];
		random.nextBytes(bytes);
		return Math.abs(new BigInteger(bytes).intValue());
	}

	public static Map<String, BigInteger> save(
            BigInteger sharedPrime, BigInteger sharedBase,
            BigInteger aliceSecret, BigInteger bobSecret,
            BigInteger alicePublic, BigInteger bobPublic,
            BigInteger aliceCalculatedSecret, BigInteger bobCalculatedSecret) {

        Map<String, BigInteger> exchange = new HashMap<>();
     	exchange.put("p", sharedPrime);
       	exchange.put("g", sharedBase);
   	 	exchange.put("a_secret", aliceSecret);
    	exchange.put("b_secret", bobSecret);
    	exchange.put("a_public", alicePublic);
    	exchange.put("b_public", bobPublic);
    	exchange.put("a_calc_secret", aliceCalculatedSecret);
    	exchange.put("b_calc_secret", bobCalculatedSecret);

		return exchange;
    }

	public static Map<String, BigInteger> runDiffie(){
		BigInteger SharedPrime = BigInteger.valueOf(generatePrime(100, 300));
		BigInteger SharedBase = BigInteger.valueOf(generateRandom(2));
		
		BigInteger aliceSecret = BigInteger.valueOf(generateRandom(2));
		BigInteger bobSecret = BigInteger.valueOf(generateRandom(2));
		
		BigInteger alicePublic = SharedBase.modPow(aliceSecret, SharedPrime);
		BigInteger bobPublic =SharedBase.modPow(bobSecret, SharedPrime);
		
		BigInteger aliceCalSecret = bobPublic.modPow(aliceSecret, SharedPrime);
		BigInteger bobCalSecret = alicePublic.modPow(bobSecret, SharedPrime);

		return save(SharedPrime, SharedBase, aliceSecret, bobSecret, alicePublic, bobPublic, aliceCalSecret, bobCalSecret);

	}
	

	


	
	// @Override
	// public void initialize(DTNHost host, List<MessageListener> mListeners) {
	// 	super.initialize(host, mListeners);
	// 	this.sendingConnections = new ArrayList<Connection>(1);
	// 	this.lastTtlCheck = 0;
	// }
	
	
}
