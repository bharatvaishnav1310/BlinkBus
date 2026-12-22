from __future__ import annotations

from typing import Literal

from fastapi import APIRouter, Request, status
from pydantic import BaseModel, Field

from app.models.schemas import ActorRole, HandshakeInitiator, HandshakeOutcome

router = APIRouter(tags=["handshakes"])


class HandshakeCreateRequest(BaseModel):
    rider_session_id: str = Field(..., min_length=1)
    trip_id: str = Field(..., min_length=1)
    initiated_by: HandshakeInitiator


class HandshakeRespondRequest(BaseModel):
    actor_role: ActorRole
    decision: Literal["accept", "reject"]


class HandshakeCompleteRequest(BaseModel):
    outcome: HandshakeOutcome


@router.post("/handshake/create", status_code=status.HTTP_201_CREATED)
async def create_handshake(
    payload: HandshakeCreateRequest, request: Request
) -> dict:
    return await request.app.state.handshake_service.create_handshake(
        rider_session_id=payload.rider_session_id,
        trip_id=payload.trip_id,
        initiated_by=payload.initiated_by,
    )


@router.post("/handshake/{handshake_id}/respond")
async def respond_handshake(
    handshake_id: str, payload: HandshakeRespondRequest, request: Request
) -> dict:
    return await request.app.state.handshake_service.respond_handshake(
        handshake_id=handshake_id,
        actor_role=payload.actor_role,
        decision=payload.decision,
    )


@router.post("/handshake/{handshake_id}/complete")
async def complete_handshake(
    handshake_id: str, payload: HandshakeCompleteRequest, request: Request
) -> dict:
    return await request.app.state.handshake_service.complete_handshake(
        handshake_id=handshake_id,
        outcome=payload.outcome,
    )
