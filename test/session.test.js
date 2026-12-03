import test from 'node:test';
import assert from 'node:assert/strict';
import {validateBrowserTransaction} from '../mock-relying-party-service/esignetService.js';
import {prepareTransaction,startTransaction,consumeTransaction,clearSession,storeProfile,getProfile,addApplication,getApplications} from '../mock-relying-party-ui/src/session.js';
const storage=new Map();
Object.defineProperty(globalThis,'sessionStorage',{value:{getItem:k=>storage.get(k)??null,setItem:(k,v)=>storage.set(k,v),removeItem:k=>storage.delete(k)},configurable:true});
test('browser transaction is random, consumed and validated',()=>{
 const tx=startTransaction();assert.deepEqual(validateBrowserTransaction(tx),tx);
 assert.throws(()=>validateBrowserTransaction({...tx,verifier:'short'}));
 assert.throws(()=>validateBrowserTransaction({...tx,expiresAt:0}));
 assert.deepEqual(consumeTransaction(tx.state),tx);assert.throws(()=>consumeTransaction(tx.state));
 const other=startTransaction();assert.notEqual(other.state,tx.state);assert.throws(()=>consumeTransaction('wrong'));
});
test('demo data is cleared on sign out',()=>{
 storeProfile({name:'Test Resident'});assert.equal(getProfile().name,'Test Resident');
 addApplication({service:'NEW',category:'Passenger car',appointment:'2026-12-01'});
 assert.equal(getApplications().length,1);clearSession();assert.equal(getProfile(),null);assert.equal(getApplications().length,0);
});

test('rendering a sign-in button does not overwrite an active transaction or start its expiry',()=>{
 clearSession();
 const active=startTransaction();
 const prepared=prepareTransaction();
 assert.notEqual(prepared.state,active.state);
 assert.equal(prepared.expiresAt,undefined);
 assert.deepEqual(consumeTransaction(active.state),active);
 const before=Date.now();
 const clicked=startTransaction(prepared);
 assert.equal(clicked.state,prepared.state);
 assert.equal(clicked.nonce,prepared.nonce);
 assert.equal(clicked.verifier,prepared.verifier);
 assert.ok(clicked.expiresAt>=before+600000);
 assert.deepEqual(validateBrowserTransaction(clicked),clicked);
 assert.deepEqual(consumeTransaction(clicked.state),clicked);
});
test('callback rejects missing, mismatched and expired browser state with distinct reasons',()=>{
 clearSession();
 assert.throws(()=>consumeTransaction('missing'),/transaction not found/);
 startTransaction();
 assert.throws(()=>consumeTransaction('wrong'),/state does not match/);
 const tx=startTransaction();
 storage.set('drivenext.oidc.transaction',JSON.stringify({...tx,expiresAt:Date.now()-1}));
 assert.throws(()=>consumeTransaction(tx.state),/request expired/);
});
