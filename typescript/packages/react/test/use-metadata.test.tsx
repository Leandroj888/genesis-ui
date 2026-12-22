// @vitest-environment jsdom
import { renderToString } from 'react-dom/server';
import { act, renderHook, waitFor } from '@testing-library/react';
import { expect, it } from 'vitest';
import { MetadataClientError, createUiInstrumentation } from '@genesis-local/core';
import type { MetadataDocument } from '@genesis-local/core';
import { useMetadata } from '../src/index.js';
const metadata:MetadataDocument={schemaVersion:'poc-3',resource:'customer',view:'form',viewType:'form',title:{key:'customer.title',defaultValue:'Customer'},fields:[]};
it('observes successful retrieval and exposes a loading state before completion',async()=>{
 let resolve!:(metadata:MetadataDocument)=>void;let signal!:AbortSignal;const events:unknown[][]=[];
 const load=(input:AbortSignal)=>{signal=input;return new Promise<MetadataDocument>(done=>{resolve=done;});};
 const telemetry=createUiInstrumentation((...event)=>events.push(event),()=>0);
 const hook=renderHook(()=>useMetadata(load,telemetry));expect(hook.result.current).toEqual({status:'loading'});
 await act(async()=>resolve(metadata));expect(hook.result.current).toEqual({status:'ready',metadata});expect(events).toEqual([['genesis.ui.metadata',0,true]]);hook.unmount();expect(signal.aborted).toBe(true);
});
it('masks unknown failures while preserving safe client error codes',async()=>{
 for(const error of [new Error('private.Secret'),new MetadataClientError('incompatible-version')]) {
  const events:unknown[][]=[];const telemetry=createUiInstrumentation((...event)=>events.push(event),()=>0);const load=async()=>{throw error;};const hook=renderHook(()=>useMetadata(load,telemetry));await waitFor(()=>expect(hook.result.current.status).toBe('error'));
  expect(hook.result.current).toEqual({status:'error',code:error instanceof MetadataClientError?'incompatible-version':'network'});expect(events).toEqual([['genesis.ui.metadata',0,false]]);hook.unmount();
 }
});
it('cancels obsolete requests and ignores late success and failure',async()=>{
 for(const rejectOld of [false,true]) {
  let complete!:(value:MetadataDocument)=>void;let reject!:(reason:Error)=>void;let signal!:AbortSignal;
  const old=(input:AbortSignal)=>{signal=input;return new Promise<MetadataDocument>((resolve,fail)=>{complete=resolve;reject=fail;});};
  const current=async()=>({...metadata,resource:'latest'});
  const hook=renderHook(({load})=>useMetadata(load),{initialProps:{load:old}});hook.rerender({load:current});expect(signal.aborted).toBe(true);
  await waitFor(()=>expect(hook.result.current).toEqual({status:'ready',metadata:{...metadata,resource:'latest'}}));
  await act(async()=>{if(rejectOld)reject(new Error('old'));else complete(metadata);});expect(hook.result.current).toEqual({status:'ready',metadata:{...metadata,resource:'latest'}});hook.unmount();
 }
});

it('provides a loading snapshot before effects, including server rendering',()=>{
 const load=async()=>metadata;
 function Initial(){return <span>{useMetadata(load).status}</span>;}
 expect(renderToString(<Initial/>)).toBe('<span>loading</span>');
});
