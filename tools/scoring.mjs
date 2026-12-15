// JS mirror of ScoutScoring.kt — keep rules identical. Used to test scoring
// without Android SDK; Kotlin unit test asserts the same fixture outcomes.
export function score(c){
  let s=100; const r=[];
  if(c.honeypot===true){s-=60;r.push("honeypot flag");}
  if(c.mintAuthorityAlive===true){s-=25;r.push("mint authority still live");}
  else if(c.mintAuthorityAlive==null){s-=8;r.push("mint authority unknown");}
  else r.push("mint authority revoked");
  if(c.freezeAuthorityAlive===true){s-=15;r.push("freeze authority still live");}
  if(c.reserveUsd<5000){s-=30;r.push(`thin liquidity $${Math.trunc(c.reserveUsd)}`);}
  else if(c.reserveUsd<20000){s-=15;r.push(`low liquidity $${Math.trunc(c.reserveUsd)}`);}
  else if(c.reserveUsd<100000){s-=5;r.push(`liquidity $${Math.trunc(c.reserveUsd)}`);}
  else r.push(`deep liquidity $${Math.trunc(c.reserveUsd)}`);
  if(c.top10HolderPct==null){s-=8;r.push("holder concentration unknown");}
  else if(c.top10HolderPct>60){s-=25;r.push(`top-10 holders ${Math.trunc(c.top10HolderPct)}%`);}
  else if(c.top10HolderPct>40){s-=12;r.push(`top-10 holders ${Math.trunc(c.top10HolderPct)}%`);}
  else r.push(`holders spread (top-10 ${Math.trunc(c.top10HolderPct)}%)`);
  if(c.holderCount!=null&&c.holderCount<100){s-=10;r.push(`only ${c.holderCount} holders`);}
  if(c.poolAgeHours<1){s-=10;r.push("pool <1h old");}
  else if(c.poolAgeHours<6){s-=4;r.push(`pool ${Math.trunc(c.poolAgeHours)}h old`);}
  const trades=c.buys24h+c.sells24h;
  if(trades>0&&c.sells24h>c.buys24h*2){s-=10;r.push(`sell pressure ${c.sells24h} sells vs ${c.buys24h} buys`);}
  if(c.volume24hUsd>0&&c.reserveUsd>0&&c.volume24hUsd/c.reserveUsd>10){s-=8;r.push(`volume/liquidity churn x${Math.trunc(c.volume24hUsd/c.reserveUsd)}`);}
  if(c.gtScore!=null&&c.gtScore<30){s-=10;r.push(`GT score ${Math.trunc(c.gtScore)}`);}
  s=Math.max(0,Math.min(100,s));
  const verdict=(c.honeypot===true||s<40)?"REJECT":(s<70?"WATCH":"PASS");
  return {symbol:c.symbol,score:s,verdict,reasons:r};
}
