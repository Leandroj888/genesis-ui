import { useEffect, useState } from 'react';
import { MetadataClientError, createUiInstrumentation } from '@genesis-local/core';
import type { ClientErrorCode, MetadataDocument, UiInstrumentation } from '@genesis-local/core';
export type MetadataLoader = (signal: AbortSignal) => Promise<MetadataDocument>;
export type MetadataState = {readonly status:'loading'} | {readonly status:'ready';readonly metadata:MetadataDocument} | {readonly status:'error';readonly code:ClientErrorCode};
const unobserved=createUiInstrumentation();
export function useMetadata(load:MetadataLoader,instrumentation:UiInstrumentation=unobserved):MetadataState {
  const [state,setState]=useState<MetadataState>({status:'loading'});
  useEffect(()=>{
    const controller=new AbortController();const finish=instrumentation.start('genesis.ui.metadata');
    setState({status:'loading'});
    void load(controller.signal).then(metadata=>{
      finish(true);if(!controller.signal.aborted) setState({status:'ready',metadata});
    },error=>{
      finish(false);if(!controller.signal.aborted) setState({status:'error',code:error instanceof MetadataClientError?error.code:'network'});
    });
    return ()=>controller.abort();
  },[load,instrumentation]);
  return state;
}
