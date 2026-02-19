import 'package:flutter/material.dart';
import '../providers/tabProvider.dart';
import 'package:provider/provider.dart';
import '../widgets/logo.dart';
import '../providers/travelFormProvider.dart';
import '../providers/auth_provider.dart';
import '../services/api_service.dart';
import 'package:url_launcher/url_launcher.dart';

class ReceiptPage extends StatefulWidget {
  const ReceiptPage({super.key});

  @override
  State<ReceiptPage> createState() => _ReceiptPageState();
}

class _ReceiptPageState extends State<ReceiptPage> {
  bool isSubmitting = false;
  bool isBooked = false;
  int? lastBookingId;

  Future<void> _submitBooking() async {
    if (isSubmitting) return;

    setState(() {
      isSubmitting = true;
    });

    try {
      final travelProvider = Provider.of<TravelFormProvider>(context, listen: false);
      final authProvider = Provider.of<AuthProvider>(context, listen: false);

      if (!authProvider.isLoggedIn) {
        throw Exception('User not logged in');
      }

      final bookingRequest = BookingRequest(
        flightId: 1,
        userId: authProvider.loggedInUserId ?? 1,
        hotelId: null,
        hotelNights: travelProvider.endDate != null && travelProvider.startDate != null
            ? travelProvider.endDate!.difference(travelProvider.startDate!).inDays
            : null,
        taxiId: null,
        seniorCount: travelProvider.seniorCount,
        adultCount: travelProvider.adultCount,
        childCount: travelProvider.childCount,
        contactEmail: authProvider.loggedInUserEmail!,
        contactPhone: '123456789',
      );

      final response = await ApiService.createBooking(bookingRequest);

      setState(() {
        isBooked = true;
        lastBookingId = response.id;
      });

      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text("Booking created successfully!"),
            backgroundColor: Color(0xFF4CAF50),
          ),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text("Error: $e"),
            backgroundColor: Colors.red,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() {
          isSubmitting = false;
        });
      }
    }
  }

  Future<void> _downloadReceipt() async {
    if (lastBookingId == null) return;

    final String url = 'http://localhost:8080/api/bookings/$lastBookingId/download';

    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(Uri.parse(url), mode: LaunchMode.externalApplication);
    } else {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text("Could not launch download URL")),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final tabProvider = Provider.of<TabProvider>(context, listen: false);
    final provider = Provider.of<TravelFormProvider>(context);

    const receiptTextStyle = TextStyle(
      fontFamily: 'RobotoMono',
      fontSize: 15,
      color: Colors.black87,
      height: 1.3,
    );

    return Scaffold(
      backgroundColor: Colors.blue[200],
      appBar: AppBar(
        backgroundColor: Colors.blue[200],
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back, color: Colors.white, size: 26),
          onPressed: () => tabProvider.setIndex(0), // На почетна
        ),
        title: const Text(
          'Receipt',
          style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold),
        ),
        centerTitle: true,
        actions: [
          if (isBooked)
            IconButton(
              icon: const Icon(Icons.download, color: Colors.white),
              onPressed: _downloadReceipt,
            ),
        ],
      ),
      body: SafeArea(
        child: SingleChildScrollView( // РЕШЕНИЕ ЗА OVERFLOW
          child: Padding(
            padding: const EdgeInsets.fromLTRB(22, 10, 22, 30),
            child: Container(
              decoration: BoxDecoration(
                color: const Color.fromRGBO(253, 177, 224, 1.0),
                borderRadius: BorderRadius.circular(14),
                boxShadow: const [
                  BoxShadow(color: Colors.black12, blurRadius: 12, offset: Offset(0, 4)),
                ],
              ),
              padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const Center(child: LogoWidget()),
                  const SizedBox(height: 15),
                  Divider(color: Colors.white.withOpacity(0.5), thickness: 1),
                  const SizedBox(height: 10),

                  _buildReceiptRow('Name', 'Marija', receiptTextStyle),
                  const SizedBox(height: 8),
                  _buildReceiptRow('Flight', '${provider.fromPlace ?? ''} → ${provider.toPlace ?? ''}', receiptTextStyle),
                  const SizedBox(height: 8),
                  _buildReceiptRow('Hotel', provider.selectedHotel ?? 'None', receiptTextStyle),
                  const SizedBox(height: 12),

                  Text('Tickets:', style: receiptTextStyle.copyWith(fontWeight: FontWeight.bold)),
                  Container(
                    margin: const EdgeInsets.only(top: 5, bottom: 5),
                    padding: const EdgeInsets.all(8),
                    decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.2),
                        borderRadius: BorderRadius.circular(8)
                    ),
                    child: Row(
                      mainAxisAlignment: MainAxisAlignment.spaceAround,
                      children: [
                        _buildTicketInfo('Sr', provider.seniorCount),
                        _buildTicketInfo('Ad', provider.adultCount),
                        _buildTicketInfo('Ch', provider.childCount),
                      ],
                    ),
                  ),

                  _buildReceiptRow('Taxi', provider.taxiChosen ? 'Chosen' : 'Not chosen', receiptTextStyle),
                  const SizedBox(height: 15),
                  Divider(color: Colors.white.withOpacity(0.5), thickness: 1),
                  const SizedBox(height: 15),

                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text("Total price:", style: receiptTextStyle.copyWith(fontWeight: FontWeight.bold, fontSize: 18)),
                      Text(
                        "\$${(provider.flightPrice + (provider.taxiChosen ? provider.taxiPrice : 0)).toStringAsFixed(2)}",
                        style: const TextStyle(
                          fontFamily: 'RobotoMono',
                          fontSize: 26,
                          fontWeight: FontWeight.w900,
                          color: Colors.black87,
                        ),
                      ),
                    ],
                  ),

                  const SizedBox(height: 30),

                  // КОПЧИЊА ЗА АКЦИЈА
                  ElevatedButton(
                    onPressed: (isSubmitting || isBooked) ? null : _submitBooking,
                    style: ElevatedButton.styleFrom(
                      backgroundColor: isBooked ? Colors.green[400] : Colors.blue[400],
                      disabledBackgroundColor: isBooked ? Colors.green[400] : Colors.grey,
                      padding: const EdgeInsets.symmetric(vertical: 14),
                      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                    ),
                    child: isSubmitting
                        ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(color: Colors.white, strokeWidth: 2))
                        : Text(
                      isBooked ? 'PAID SUCCESSFULLY' : 'PAY NOW',
                      style: const TextStyle(fontSize: 16, color: Colors.white, fontWeight: FontWeight.bold),
                    ),
                  ),

                  if (isBooked) ...[
                    const SizedBox(height: 12),
                    OutlinedButton.icon(
                      onPressed: _downloadReceipt,
                      icon: const Icon(Icons.picture_as_pdf, size: 20),
                      label: const Text("DOWNLOAD RECEIPT"),
                      style: OutlinedButton.styleFrom(
                        foregroundColor: Colors.blue[700],
                        side: BorderSide(color: Colors.blue[700]!),
                        padding: const EdgeInsets.symmetric(vertical: 12),
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                      ),
                    ),
                  ],

                  const SizedBox(height: 20),
                  Center(
                    child: Text(
                      'Thank you for your purchase!',
                      style: receiptTextStyle.copyWith(
                        fontSize: 13,
                        fontStyle: FontStyle.italic,
                        color: Colors.black54,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildTicketInfo(String label, int count) {
    return Column(
      children: [
        Text(label, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 12)),
        Text(count.toString(), style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w900)),
      ],
    );
  }

  Widget _buildReceiptRow(String label, String value, TextStyle style) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text('$label:', style: style.copyWith(fontWeight: FontWeight.w600)),
        const SizedBox(width: 10),
        Flexible(child: Text(value, style: style, textAlign: TextAlign.right, overflow: TextOverflow.ellipsis)),
      ],
    );
  }
}