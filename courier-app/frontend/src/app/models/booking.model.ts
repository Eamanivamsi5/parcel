export interface Booking {
  id: number;
  bookingId: string;
  customer: any; // User reference
  receiverName: string;
  receiverAddress: string;
  receiverPin: string;
  receiverMobile: string;
  parcelWeightInGram: number;
  parcelContentsDescription: string;
  parcelDeliveryType: DeliveryType;
  parcelPackingPreference: PackingPreference;
  parcelPickupTime?: Date;
  parcelDropoffTime?: Date;
  parcelServiceCost: number;
  parcelPaymentTime: Date;
  status: BookingStatus;
  createdAt: Date;
  updatedAt: Date;
}

export enum DeliveryType {
  STANDARD = 'STANDARD',
  EXPRESS = 'EXPRESS',
  SAME_DAY = 'SAME_DAY'
}

export enum PackingPreference {
  BASIC = 'BASIC',
  PREMIUM = 'PREMIUM'
}

export enum BookingStatus {
  NEW = 'NEW',
  SCHEDULED = 'SCHEDULED',
  PICKED_UP = 'PICKED_UP',
  ASSIGNED = 'ASSIGNED',
  BOOKED = 'BOOKED',
  IN_TRANSIT = 'IN_TRANSIT',
  DELIVERED = 'DELIVERED',
  CANCELLED = 'CANCELLED'
}

export interface BookingRequest {
  receiverName: string;
  receiverAddress: string;
  receiverPin: string;
  receiverMobile: string;
  parcelWeightInGram: number;
  parcelContentsDescription: string;
  parcelDeliveryType: DeliveryType;
  parcelPackingPreference: PackingPreference;
  parcelPickupTime?: Date;
  parcelDropoffTime?: Date;
}

export interface BookingResponse {
  bookingId: string;
  serviceCost: number;
  status: string;
}