from __future__ import annotations

from app.config import ApiError, make_id, utc_now
from app.models.schemas import HisabTotals, PaymentMode, TicketResponse
from app.repositories.interfaces import StateRepository, TicketRecord
from app.services.route_service import RouteService


class HisabService:
    """Lightweight Cash/UPI fare ledger with WhatsApp closing summary."""

    def __init__(self, repo: StateRepository, route_service: RouteService) -> None:
        self.repo = repo
        self.route_service = route_service

    async def record_ticket(
        self,
        trip_id: str,
        fare_inr: int,
        payment_mode: PaymentMode,
        count: int,
    ) -> TicketResponse:
        trip = await self.repo.get_trip(trip_id)
        if trip is None:
            raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")

        entry_total = fare_inr * count
        ticket = TicketRecord(
            ticket_id=make_id("tkt"),
            trip_id=trip_id,
            fare_inr=fare_inr,
            payment_mode=payment_mode,
            count=count,
            entry_total_inr=entry_total,
            created_at=utc_now(),
        )
        await self.repo.add_ticket(ticket)

        all_tickets = await self.repo.list_tickets_for_trip(trip_id)
        passengers_count = sum(t.count for t in all_tickets)
        cash_total = sum(t.entry_total_inr for t in all_tickets if t.payment_mode == "cash")
        upi_total = sum(t.entry_total_inr for t in all_tickets if t.payment_mode == "upi")
        grand_total = cash_total + upi_total

        route = self.route_service.require_route(trip.route_id)
        whatsapp_summary = (
            f"Blink Bus Hisab (हिसाब) | {trip.vehicle_code} | {route.display_name} "
            f"| Pax: {passengers_count} | Cash (नकद): ₹{cash_total} "
            f"| UPI: ₹{upi_total} | Total (कुल): ₹{grand_total}"
        )

        return TicketResponse(
            ticket_id=ticket.ticket_id,
            trip_id=trip_id,
            fare_inr=fare_inr,
            payment_mode=payment_mode,
            count=count,
            entry_total_inr=entry_total,
            totals=HisabTotals(
                passengers_count=passengers_count,
                cash_total_inr=cash_total,
                upi_total_inr=upi_total,
                grand_total_inr=grand_total,
            ),
            whatsapp_summary=whatsapp_summary,
        )
