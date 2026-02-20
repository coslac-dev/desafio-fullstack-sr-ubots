
package com.flowpay.distribution.messaging;

import com.flowpay.distribution.model.Attendance;

public interface IQueueProducer {
    void sendAttendanceToQueue(Attendance attendance);
}
