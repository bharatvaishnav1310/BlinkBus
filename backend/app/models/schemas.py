from __future__ import annotations

from typing import Literal, Optional

from pydantic import BaseModel, ConfigDict, Field

FreshnessState = Literal["live", "delayed", "stale"]
VehicleType = Literal["bus", "cab"]
ActorRole = Literal["rider", "bus", "cab"]
HandshakeInitiator = Literal["rider", "vehicle"]
HandshakeStatus = Literal[
    "pending",
    "accepted",
    "rejected",
    "expired",
    "cancelled",
    "boarded",
    "no_show",
]
HandshakeOutcome = Literal["boarded", "no_show"]
PaymentMode = Literal["cash", "upi"]
TripStatus = Literal["active", "ended"]
EndReason = Literal["ended_early", "completed"]


class ErrorResponse(BaseModel):
    error_code: str
    message: str


class HealthResponse(BaseModel):
    status: Literal["ok"] = "ok"
    service: str = "blinkbus-backend"
    timestamp: str
    active_trips: int
    active_riders: int
    active_handshakes: int
    ws_connections: int


class StopModel(BaseModel):
    stop_id: str
    name: str
    name_hi: str
    lat: float
    lng: float
    order_index: int
    is_bypass: bool


class RouteModel(BaseModel):
    route_id: str
    display_name: str
    display_name_hi: str
    variant_label: str
    is_bypass_route: bool
    reverse_route_id: Optional[str] = None
    approx_distance_km: float
    stops: list[StopModel]
    polyline: list[list[float]]


class RoutesResponse(BaseModel):
    coordinates_note: str
    routes: list[RouteModel]


class RiderSessionCreateRequest(BaseModel):
    display_name: str = Field(..., min_length=1, max_length=80)
    pickup_stop_id: str = Field(..., min_length=1)
    drop_stop_id: str = Field(..., min_length=1)


class RiderSessionUpdateRequest(BaseModel):
    pickup_stop_id: Optional[str] = None
    drop_stop_id: Optional[str] = None
    still_at_spot: Optional[bool] = None
    got_a_ride: Optional[bool] = None


class RiderSessionResponse(BaseModel):
    rider_session_id: str
    display_name: str
    pickup_stop_id: str
    pickup_stop_name: str
    pickup_lat: float
    pickup_lng: float
    drop_stop_id: str
    drop_stop_name: str
    active: bool
    got_a_ride: bool
    confirmed_handshake_id: Optional[str] = None
    last_confirmed_at: str
    created_at: str


class MatchedVehicle(BaseModel):
    trip_id: str
    vehicle_code: str
    vehicle_type: VehicleType
    operator_name: str
    route_id: str
    route_display_name: str
    variant_label: str
    is_bypass_route: bool
    seats_available: bool
    lat: float
    lng: float
    speed_kmh: float
    current_progress_index: float
    distance_to_pickup_km: float
    eta_minutes: int
    freshness: FreshnessState
    last_seen_seconds: int
    last_location_at: str
    active_handshake_id: Optional[str] = None
    active_handshake_status: Optional[HandshakeStatus] = None


class FilteredOutSummary(BaseModel):
    total_active_trips: int
    matched: int
    wrong_direction: int
    seats_full: int
    route_mismatch: int
    already_passed: int
    stale_gps: int
    rejected: int


class FilteredVehicle(BaseModel):
    trip_id: str
    vehicle_code: str
    vehicle_type: VehicleType
    route_id: str
    variant_label: str
    lat: float
    lng: float
    freshness: FreshnessState
    filter_code: str
    filter_reason: str


class VehicleMatchResponse(BaseModel):
    rider_session_id: str
    pickup_stop_id: str
    drop_stop_id: str
    evaluated_at: str
    matched_vehicles: list[MatchedVehicle]
    filtered_out_summary: FilteredOutSummary
    filtered_out_vehicles: list[FilteredVehicle] = []


class TripStartRequest(BaseModel):
    vehicle_code: str = Field(..., min_length=1, max_length=40)
    vehicle_type: VehicleType
    operator_name: str = Field(..., min_length=1, max_length=80)
    route_id: str = Field(..., min_length=1)
    seats_available: bool = True
    gps_active: bool


class TripStatusUpdateRequest(BaseModel):
    seats_available: Optional[bool] = None
    flip_return_route: Optional[bool] = None
    end_early: Optional[bool] = None
    end_trip: Optional[bool] = None


class TripResponse(BaseModel):
    trip_id: str
    vehicle_code: str
    vehicle_type: VehicleType
    operator_name: str
    route_id: str
    route_display_name: str
    variant_label: str
    is_bypass_route: bool
    reverse_route_id: Optional[str] = None
    status: TripStatus
    seats_available: bool
    gps_active: bool
    lat: float
    lng: float
    speed_kmh: float
    current_progress_index: float
    freshness: FreshnessState
    last_seen_seconds: int
    last_location_at: str
    started_at: str
    ended_at: Optional[str] = None


class TripStatusResponse(TripResponse):
    end_reason: Optional[EndReason] = None


class TripLocationUpdateRequest(BaseModel):
    lat: float = Field(..., ge=-90.0, le=90.0)
    lng: float = Field(..., ge=-180.0, le=180.0)
    speed_kmh: float = Field(..., ge=0.0, le=200.0)


class TripLocationResponse(BaseModel):
    trip_id: str
    lat: float
    lng: float
    speed_kmh: float
    current_progress_index: float
    freshness: FreshnessState
    last_seen_seconds: int
    distance_to_final_stop_km: float
    route_end_approaching: bool
    timestamp: str


class WaitingRiderItem(BaseModel):
    rider_session_id: str
    display_name: str
    pickup_stop_id: str
    pickup_stop_name: str
    pickup_order_index: int
    drop_stop_id: str
    drop_stop_name: str
    distance_ahead_km: float
    pickup_lat: float
    pickup_lng: float
    active_handshake_id: Optional[str] = None
    active_handshake_status: Optional[HandshakeStatus] = None


class WaitingClusterItem(BaseModel):
    cluster_id: str
    stop_id: str
    stop_name: str
    lat: float
    lng: float
    waiting_count: int
    distance_ahead_km: float
    radius_m: int
    representative_rider_session_id: str
    active_handshake_id: Optional[str] = None
    active_handshake_status: Optional[HandshakeStatus] = None


class WaitingResponse(BaseModel):
    trip_id: str
    vehicle_type: VehicleType
    route_id: str
    total_waiting_ahead: int
    riders: list[WaitingRiderItem]
    clusters: list[WaitingClusterItem]


class TicketCreateRequest(BaseModel):
    fare_inr: int = Field(..., gt=0, le=50000)
    payment_mode: PaymentMode
    count: int = Field(..., ge=1, le=200)


class HisabTotals(BaseModel):
    passengers_count: int
    cash_total_inr: int
    upi_total_inr: int
    grand_total_inr: int


class TicketResponse(BaseModel):
    ticket_id: str
    trip_id: str
    fare_inr: int
    payment_mode: PaymentMode
    count: int
    entry_total_inr: int
    totals: HisabTotals
    whatsapp_summary: str


class HandshakeObject(BaseModel):
    """Placeholder schema matching API_CONTRACT.md for Part 3."""

    model_config = ConfigDict(extra="allow")

    handshake_id: str
    rider_session_id: str
    rider_display_name: str
    trip_id: str
    vehicle_code: str
    vehicle_type: VehicleType
    operator_name: str
    route_id: str
    pickup_stop_id: str
    pickup_stop_name: str
    drop_stop_id: str
    drop_stop_name: str
    initiated_by: HandshakeInitiator
    status: HandshakeStatus
    outcome: Optional[HandshakeOutcome] = None
    created_at: str
    expires_at: str
    remaining_seconds: int
    updated_at: str


class DemoResetCleared(BaseModel):
    riders: int
    trips: int
    handshakes: int
    tickets: int


class DemoResetResponse(BaseModel):
    status: Literal["reset_complete"] = "reset_complete"
    timestamp: str
    cleared: DemoResetCleared
